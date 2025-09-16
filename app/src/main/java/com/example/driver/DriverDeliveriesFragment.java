package com.example.driver;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DriverDeliveriesFragment extends Fragment {

    DatabaseReference databaseRef;
    FirebaseAuth auth;

    DriverDeliveriesAdapter currentDeliveryAdapter;
    DriverDeliveriesAdapter finishedDeliveryAdapter;
    List<DeliveryData> currentDeliveries, finishedDeliveries;
    TextView textNoDeliveries;
    RecyclerView currentDeliveriesRecyclerView, finishedDeliveriesRecyclerView;
    static final int REQUEST_CODE_FINISH = 1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_driver_deliveries, container, false);

        // RecyclerView setup code...
        currentDeliveriesRecyclerView = view.findViewById(R.id.recycler_view_current_deliveries);
        finishedDeliveriesRecyclerView = view.findViewById(R.id.recycler_view_finished_deliveries);
        textNoDeliveries = view.findViewById(R.id.text_no_deliveries);


        currentDeliveriesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        currentDeliveries = new ArrayList<>(); // Initialize the list with DeliveryData
        currentDeliveryAdapter = new DriverDeliveriesAdapter(requireContext(),currentDeliveries, this::finishDelivery);
        currentDeliveriesRecyclerView.setAdapter(currentDeliveryAdapter);

        finishedDeliveriesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        finishedDeliveries = new ArrayList<>(); // Initialize finished deliveries list
        finishedDeliveryAdapter = new DriverDeliveriesAdapter(requireContext(),finishedDeliveries, null); // Finished deliveries adapter
        finishedDeliveriesRecyclerView.setAdapter(finishedDeliveryAdapter);

        updateNoDeliveriesText();

        loadActiveDeliveries();
        loadFinishedDeliveries();

        return view;
    }

    // Handle the result when an activity finishes
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_FINISH && resultCode == RESULT_OK) {
            int position = data.getIntExtra("position", -1);
            if (position != -1) {
                // Move delivery from current to finished deliveries
                DeliveryData finishedDelivery = currentDeliveries.remove(position);
                finishedDeliveries.add(finishedDelivery);

                currentDeliveryAdapter.notifyItemRemoved(position);
                finishedDeliveryAdapter.notifyItemInserted(finishedDeliveries.size() - 1);

                updateNoDeliveriesText();
                Log.d("DriverDeliveriesFragment", "Received position: " + position);
            }
        }
    }

//    private void createDelivery() {
//        deliveryData newDelivery = new deliveryData(R.drawable.alerts_icon, "New Title", "New Description");
//        currentDeliveries.add(newDelivery);
//        currentDeliveryAdapter.notifyItemInserted(currentDeliveries.size() - 1);
//        updateNoDeliveriesText();
//    }

    private void finishDelivery(int position) {
        DeliveryData finishedDelivery = currentDeliveries.remove(position);
        currentDeliveryAdapter.notifyItemRemoved(position);

        // Add the delivery to finished list
        finishedDeliveries.add(finishedDelivery);
        finishedDeliveryAdapter.notifyItemInserted(finishedDeliveries.size() - 1);

        updateNoDeliveriesText();
    }

    private void loadActiveDeliveries() {
        auth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();
        String driverId = auth.getCurrentUser().getUid();

        // Fetch pending deliveries for the driver
        databaseRef.child("Orders").child("active")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        currentDeliveries.clear(); // Clear the list to avoid duplicates
                        for (DataSnapshot deliverySnapshot : snapshot.getChildren()) {
                            DeliveryData deliveryData = deliverySnapshot.getValue(DeliveryData.class);

                            // Check if the deliveryData is valid and if it matches the driverId
                            if (deliveryData != null && driverId.equals(deliveryData.getDriverId())) {
                                currentDeliveries.add(deliveryData);
                                Log.d("OrderData", "Order loaded: " + deliveryData.toString());
                            } else {
                                if(deliveryData == null){
                                    Log.d("ActiveOrderData", "DeliveryData is null");
                                } else {
                                    Log.d("ActiveOrderData", "DeliveryData does not match driverId");
                                }
                            }
                        }

                        currentDeliveryAdapter.notifyDataSetChanged(); // Update the adapter after loop
                        updateNoDeliveriesText(); // Update no deliveries text
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Failed to load deliveries", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadFinishedDeliveries() {
        auth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();
        String driverId = auth.getCurrentUser().getUid();

        // Fetch pending deliveries for the driver
        databaseRef.child("Orders").child("delivered")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        finishedDeliveries.clear(); // Clear the list to avoid duplicates
                        for (DataSnapshot deliverySnapshot : snapshot.getChildren()) {
                            DeliveryData deliveryData = deliverySnapshot.getValue(DeliveryData.class);

                            // Check if the deliveryData is valid and if it matches the driverId
                            if (deliveryData != null && driverId.equals(deliveryData.getDriverId())) {
                                finishedDeliveries.add(deliveryData);
                                Log.d("OrderData", "Order loaded: " + deliveryData.toString());
                            } else {
                                Log.d("DeliveredOrderData", "DeliveryData is null or does not match driverId");
                            }
                        }

                        finishedDeliveryAdapter.notifyDataSetChanged(); // Update the adapter after loop
                        updateNoDeliveriesText(); // Update no deliveries text
                    }


                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Failed to load deliveries", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void updateNoDeliveriesText() {
        if (currentDeliveries.isEmpty()) {
            textNoDeliveries.setVisibility(View.VISIBLE);
        } else {
            textNoDeliveries.setVisibility(View.GONE);
        }
    }
}
