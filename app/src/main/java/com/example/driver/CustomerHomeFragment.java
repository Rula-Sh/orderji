package com.example.driver;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.driver.databinding.FragmentCustomerHomeBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CustomerHomeFragment extends Fragment {

    private FragmentCustomerHomeBinding binding;
    private final List<Driver> driversList = new ArrayList<>();
    private List<Driver> filteredDriversList = new ArrayList<>();
    private CustomerGridViewAdapter gridViewAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCustomerHomeBinding.inflate(inflater, container, false);

        SearchView searchDriver = binding.customerTopLayout.findViewById(R.id.search_driver);
        searchDriver.clearFocus();
        // when the customer search for a driver
        searchDriver.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterList(newText);
                return true;
            }
        });

        binding.customerTopLayout.findViewById(R.id.ic_create_order).setOnClickListener(view -> startActivity(new Intent(requireContext(), CustomerCreateOrder.class)));

        loadDriversData();
        return binding.getRoot();
    }

    private void loadDriversData() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Drivers");
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                driversList.clear(); // clear existing drivers to avoid duplication
                for (DataSnapshot driverSnapshot : dataSnapshot.getChildren()) {
                    Driver driver = driverSnapshot.getValue(Driver.class);
                    if (driver != null) {
                        driver.getGeneralInfo().setId(driverSnapshot.getKey());  // Set the driver ID from the snapshot
                        driversList.add(driver);  // Add the driver to the list
                    }
                }

                // Update the filtered list based on the loaded data
                filteredDriversList = new ArrayList<>(driversList);

                // If the adapter has already been initialized, just update the data
                if (gridViewAdapter == null) {
                    // Initialize the adapter only once
                    gridViewAdapter = new CustomerGridViewAdapter(requireContext(), filteredDriversList);
                    binding.gridViewCustomerViewDriversMiniProfiles.setAdapter(gridViewAdapter);
                } else {
                    // If the adapter is already initialized, just update the data
                    gridViewAdapter.updateData(filteredDriversList);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });
    }


    public void filterList(String text) {
        filteredDriversList.clear();
        for (Driver driver : driversList) {
            if (driver.getPersonalInfo().getFullName().toLowerCase().startsWith(text.toLowerCase())) {
                filteredDriversList.add(driver);
            }
        }

        gridViewAdapter.updateData(filteredDriversList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
