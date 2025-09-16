package com.example.driver;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CustomerOrdersFragment extends Fragment {

    private CustomerOrdersAdapter pendingOrdersAdapter, activeOrdersAdapter;
    private List<DeliveryData> pendingOrders, activeOrders;
    private TextView textNoOrders;
    private DatabaseReference ordersDatabaseRef;
    private DatabaseReference customersDatabaseRef;
    FirebaseAuth auth;
    private String customerId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_customer_orders, container, false);

        // Initialize views
        RecyclerView pendingOrdersRecyclerView = view.findViewById(R.id.recycler_view_current_orders);
        RecyclerView activeOrdersRecyclerView = view.findViewById(R.id.recycler_view_active_orders);
        textNoOrders = view.findViewById(R.id.tv_no_current_orders);

        // Initialize pending RecyclerView
        pendingOrdersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        pendingOrders = new ArrayList<>();
        pendingOrdersAdapter = new CustomerOrdersAdapter(requireContext(), pendingOrders);
        pendingOrdersRecyclerView.setAdapter(pendingOrdersAdapter);
        // Initialize active RecyclerView
        activeOrdersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        activeOrders = new ArrayList<>();
        activeOrdersAdapter = new CustomerOrdersAdapter(requireContext(), activeOrders);
        activeOrdersRecyclerView.setAdapter(activeOrdersAdapter);

        // Initialize Firebase Database references
        ordersDatabaseRef = FirebaseDatabase.getInstance().getReference("Orders");
        customersDatabaseRef = FirebaseDatabase.getInstance().getReference("Customers");
        auth = FirebaseAuth.getInstance();
        customerId = Objects.requireNonNull(auth.getCurrentUser()).getUid();

        // Load customer’s pending and active orders
        loadCustomerOrders();

        return view;
    }

    private void loadCustomerOrders() {
        // Retrieve pending and active order IDs for the current customer
        customersDatabaseRef.child(customerId).child("pendingOrders")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        pendingOrders.clear();
                        for (DataSnapshot orderIdSnapshot : snapshot.getChildren()) {
                            String orderId = orderIdSnapshot.getKey();
                            if (orderId != null) {
                                fetchOrderDetails(orderId);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle possible errors
                    }
                });
        customersDatabaseRef.child(customerId).child("activeOrders")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        activeOrders.clear();
                        for (DataSnapshot orderIdSnapshot : snapshot.getChildren()) {
                            String orderId = orderIdSnapshot.getKey();
                            if (orderId != null) {
                                fetchOrderDetails(orderId);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle possible errors
                    }
                });
    }

    private void fetchOrderDetails(String orderId) {
        // Fetch order details by order ID from the orders node
        ordersDatabaseRef.child("pending").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot orderSnapshot) {
                DeliveryData orderData = orderSnapshot.getValue(DeliveryData.class);
                if (orderData != null) {
                    pendingOrders.add(orderData);
                    pendingOrdersAdapter.notifyDataSetChanged();
                    updateNoOrdersText();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
            }
        });
        ordersDatabaseRef.child("active").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot orderSnapshot) {
                DeliveryData orderData = orderSnapshot.getValue(DeliveryData.class);
                if (orderData != null) {
                    activeOrders.add(orderData);
                    activeOrdersAdapter.notifyDataSetChanged();
                    updateNoOrdersText();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
            }
        });
    }

    private void updateNoOrdersText() {
        if (pendingOrders.isEmpty()) {
            textNoOrders.setVisibility(View.VISIBLE);
        } else {
            textNoOrders.setVisibility(View.GONE);
        }
    }


}

