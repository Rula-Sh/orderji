package com.example.driver;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.driver.databinding.ActivityCustomerHomePageBinding;

public class CustomerHomePage extends AppCompatActivity {

    ActivityCustomerHomePageBinding binding;
    // binding is a way to interact with the view in the layout.xml instead of using findViewById()

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_home_page);

        binding = ActivityCustomerHomePageBinding.inflate(getLayoutInflater());
        //rather than line 23 setContentView(...) i can use View view = binding.getRoot();... works the same
        setContentView(binding.getRoot());

        loadFragment(new CustomerHomeFragment());

        binding.customerBottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.customer_home) {
                loadFragment(new CustomerHomeFragment());
            } else if (id == R.id.customer_orders) {
                loadFragment(new CustomerOrdersFragment());
            } else if (id == R.id.customer_profile) {
                loadFragment(new CustomerProfileFragment());
            }
            return true;
        });

        //was in the driver home page class
        //creates a notification channel
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            NotificationChannel channel = new NotificationChannel(
//                    "your_channel_id",
//                    "Channel Name",
//                    NotificationManager.IMPORTANCE_DEFAULT
//            );
//            channel.setDescription("Channel Description");
//            NotificationManager notificationManager = getSystemService(NotificationManager.class);
//            notificationManager.createNotificationChannel(channel);
//        }

    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.customer_home_page_fragment_container, fragment);
        transaction.commit();
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.customer_home_page_fragment_container);

        if (currentFragment instanceof CustomerHomeFragment) {
            // If the current fragment is CustomerHomeFragment, exit the app
            finishAffinity();
            //OR
            //finish();
//            super.onBackPressed();
        } else {
            binding.customerBottomNavigation.setSelectedItemId(R.id.customer_home);
            // If the current fragment is not DriverHomeFragment, navigate to DriverHomeFragment
            loadFragment(new CustomerHomeFragment());
        }
    }
}