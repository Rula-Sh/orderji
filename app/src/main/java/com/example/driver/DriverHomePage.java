package com.example.driver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.driver.databinding.ActivityDriverHomePageBinding;
//import com.example.driver.databinding.ActivityMainBinding;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class DriverHomePage extends AppCompatActivity {

    ActivityDriverHomePageBinding binding;
    FirebaseAuth auth;
    FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_driver_home_page);

        //auth= FirebaseAuth.getInstance();
        //user= auth.getCurrentUser();
        //if(user == null){
            //startActivity(new Intent(getApplicationContext(), SignIn.class));
            //finish();
        //} else {
            binding = ActivityDriverHomePageBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            loadFragment(new DriverHomeFragment());

            binding.driverBottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();
                    if (id == R.id.driver_home) {
                        loadFragment(new DriverHomeFragment());
                    } else if (id == R.id.driver_requests) {
                        loadFragment(new DriverRequestsFragment());
                    } else if (id == R.id.driver_orders) {
                        loadFragment(new DriverDeliveriesFragment());
                    } else if (id == R.id.driver_profile) {
                        loadFragment(new DriverProfileFragment());
                    }
                    return true;
                }
            });

            //creates a notification channel
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        "your_channel_id",
                        "Channel Name",
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                channel.setDescription("Channel Description");
                NotificationManager notificationManager = getSystemService(NotificationManager.class);
                notificationManager.createNotificationChannel(channel);
            }
        //}

        //logout
        /*
         when the button is clicked:
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getApplicationContext(), SignIn.class));
            finish();
        */
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.driver_home_page_fragment_container, fragment);
        transaction.commit();
    }
    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.driver_home_page_fragment_container);

        if (currentFragment instanceof DriverHomeFragment) {
            // If the current fragment is DriverHomeFragment, exit the app
            finishAffinity();
            //OR
            //finish();
            super.onBackPressed();
        } else {
            binding.driverBottomNavigation.setSelectedItemId(R.id.driver_home);
            // If the current fragment is not DriverHomeFragment, navigate to DriverHomeFragment
            loadFragment(new DriverHomeFragment());
        }
    }


}