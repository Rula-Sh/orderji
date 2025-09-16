package com.example.driver;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DriverRequestsFragment extends Fragment {

    DatabaseReference databaseRef;
    FirebaseAuth auth;
    String driverId;
    private String driverFullName = "Any"; // Store the driver's name

    DriverDeliveryRequestsAdapter currentRequestsAdapter;
    DriverDeliveryRequestsAdapter finishedRequestsAdapter;
    List<DeliveryData> currentRequests, finishedRequests;
    TextView textNoDeliveriesRequests;
    RecyclerView pendingDeliveriesRequestsRV;
    static final int REQUEST_CODE_FINISH = 1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_driver_requests, container, false);

        pendingDeliveriesRequestsRV = view.findViewById(R.id.rv_requests);
        textNoDeliveriesRequests = view.findViewById(R.id.tv_no_requests);

        pendingDeliveriesRequestsRV.setLayoutManager(new LinearLayoutManager(getContext()));
        currentRequests = new ArrayList<>();


        updateNoRequestsText();

        loadPendingRequests();

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
//                ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
//            }
//        }

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_FINISH && resultCode == RESULT_OK) {
            int position = data.getIntExtra("position", -1);
            if (position != -1) {
                // Move delivery from current to finished deliveries
                DeliveryData finishedDelivery = currentRequests.remove(position);
                finishedRequests.add(finishedDelivery);

                currentRequestsAdapter.notifyItemRemoved(position);
                finishedRequestsAdapter.notifyItemInserted(finishedRequests.size() - 1);

                updateNoRequestsText();
                Log.d("DriverDeliveriesFragment", "Received position: " + position);
            }
        }
    }
    private void finishDelivery(int position) {
        DeliveryData finishedDelivery = currentRequests.remove(position);
        currentRequestsAdapter.notifyItemRemoved(position);

        // Add the delivery to finished list
        finishedRequests.add(finishedDelivery);
        finishedRequestsAdapter.notifyItemInserted(finishedRequests.size() - 1);

        updateNoRequestsText();
    }

    private void loadPendingRequests() {
        auth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();
        driverId = auth.getCurrentUser().getUid();

        // Fetch the driver's name once
        DatabaseReference driversRef = databaseRef.child("Drivers").child(driverId);
        driversRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    driverFullName = snapshot.child("personalInfo/firstName").getValue(String.class) + " " +
                            snapshot.child("personalInfo/lastName").getValue(String.class);

                    currentRequestsAdapter = new DriverDeliveryRequestsAdapter(requireContext(), currentRequests, driverFullName);
                    pendingDeliveriesRequestsRV.setAdapter(currentRequestsAdapter);

                    // Now fetch the pending requests
                    fetchPendingRequests();
                } else {
                    Log.d("FirebaseValue", "Driver data not found!");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", error.getMessage());
            }
        });
    }

    private void fetchPendingRequests() {
        databaseRef.child("Orders").child("pending")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        currentRequests.clear(); // Clear the list to avoid duplicates
                        for (DataSnapshot deliverySnapshot : snapshot.getChildren()) {
                            DeliveryData deliveryData = deliverySnapshot.getValue(DeliveryData.class);
                            if (deliveryData != null) {
                                // Filter orders based on the assigned driver
                                if (driverFullName != null && (deliveryData.getAssignedDriver().equals(driverFullName) ||
                                        deliveryData.getAssignedDriver().equals("Any"))) {
                                    currentRequests.add(deliveryData);
                                    Log.d("OrderData", "Order loaded: " + deliveryData.toString());
                                }
                            } else {
                                Log.d("OrderData", "DeliveryData is null");
                            }
                        }
                        currentRequestsAdapter.notifyDataSetChanged(); // Update the adapter
                        updateNoRequestsText(); // Update the no deliveries text
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Failed to load deliveries", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void updateNoRequestsText() {
        if (currentRequests.isEmpty()) {
            textNoDeliveriesRequests.setVisibility(View.VISIBLE);
        } else {
            textNoDeliveriesRequests.setVisibility(View.GONE);
        }
    }

}

