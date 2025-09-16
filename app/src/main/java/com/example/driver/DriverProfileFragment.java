package com.example.driver;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.InputStream;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;

public class DriverProfileFragment extends Fragment implements View.OnClickListener {

    View underline;
    ColorStateList defTextColor;
    int tabWidth;
    ImageButton settingsBtn;
    ImageView driverProfileIV;
    String driverPfpUrl;
    TextView driverFullNameTV, driverPhoneNumberTV;
    Button performanceBtn, detailsBtn ;
    ViewPager2 viewPager;


    DatabaseReference driverDatabaseRef;
    String driverId;
    Bundle bundle;
    FirebaseAuth auth;
    Driver driver;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_driver_profile, container, false);

        settingsBtn = view.findViewById(R.id.driver_settings_btn);
        driverProfileIV = view.findViewById(R.id.driver_profile);
        driverFullNameTV = view.findViewById(R.id.driver_name);
        driverPhoneNumberTV = view.findViewById(R.id.driver_contact_info);
        performanceBtn = view.findViewById(R.id.performance_button);
        detailsBtn = view.findViewById(R.id.details_button);
        underline = view.findViewById(R.id.underline);
        viewPager = view.findViewById(R.id.viewpager_profile);

        // Initialize Firebase Database references
        auth = FirebaseAuth.getInstance();
        driverId = Objects.requireNonNull(auth.getCurrentUser()).getUid();
        driverDatabaseRef = FirebaseDatabase.getInstance().getReference("Drivers").child(driverId);

        driverDatabaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d("SnapshotValue", Objects.requireNonNull(snapshot.getValue()).toString());
                        driver = snapshot.getValue(Driver.class);
 /*                                               bundle = new Bundle();
                        //bundle.putString("driverId", driver.getId());
                        bundle.putString("driverName", driver.getPersonalInfo().getFullName());
                        bundle.putString("driverEmail", driver.getPersonalInfo().getEmail());
                        bundle.putString("driverPhoneNumber", driver.getPersonalInfo().getPhoneNumber());
                        bundle.putString("driverDateOfBirth", driver.getPersonalInfo().getDateOfBirth());
                        bundle.putString("driverLocation", driver.getPersonalInfo().getLocation());
                        bundle.putString("driverIban", driver.getPersonalInfo().getIban());
                        bundle.putString("driverYearsOfExperience", driver.getPersonalInfo().getYearsOfExperience());
                        bundle.putString("driverVehicleInfo", driver.getPersonalInfo().getVehicleInfo());
                        bundle.putString("driverVehicleRegistrationNumber", driver.getPersonalInfo().getVehicleRegistrationNumber());
                        bundle.putString("driverVehicleLicenseURLFile", driver.getPersonalInfo().getVehicleLicenseURLFile());
                        bundle.putString("driverVehicleInsuranceURLFile", driver.getPersonalInfo().getVehicleInsuranceURLFile());

                        bundle.putString("driverTodayDeliveries",driver.getPerformanceInfo().getTodayDeliveries());
                        bundle.putString("driverTodayEarnings",driver.getPerformanceInfo().getTodayEarnings());
                        bundle.putString("driverTodayHoursWorked",driver.getPerformanceInfo().getTodayHoursWorked());
                        bundle.putString("driverLastWeekDeliveries",driver.getPerformanceInfo().getLastWeekDeliveries());
                        bundle.putString("driverLastWeekTotalEarnings",driver.getPerformanceInfo().getLastWeekTotalEarnings());
                        bundle.putString("driverLastWeekHoursWorked",driver.getPerformanceInfo().getLastWeekHoursWorked());
                        bundle.putString("driverLastMonthDeliveries",driver.getPerformanceInfo().getLastMonthDeliveries());
                        bundle.putString("driverLastMonthTotalEarnings",driver.getPerformanceInfo().getLastMonthTotalEarnings());
                        bundle.putString("driverLastMonthHoursWorked",driver.getPerformanceInfo().getLastMonthHoursWorked());
                        bundle.putString("driverRatingAverage",driver.getPerformanceInfo().getRatingAverage());
                        bundle.putString("driverTotalNumberOfRatings",driver.getPerformanceInfo().getTotalNumberOfRatings());
                        bundle.putString("driverAcceptanceRate",driver.getPerformanceInfo().getAcceptanceRate());
                        bundle.putString("driverCompletionRate",driver.getPerformanceInfo().getCompletionRate());
                        bundle.putString("driverAvgDeliveryDuration",driver.getPerformanceInfo().getAvgDeliveryDuration());
                        bundle.putString("driverAvgOnTimeDelivery",driver.getPerformanceInfo().getAvgOnTimeDelivery());
                        */

                        driverPfpUrl = driver.getPersonalInfo().getProfilePictureURLFile();
                        Log.d("ProfilePictureURL", "URL: " + driverPfpUrl);
                        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                                .connectTimeout(10, TimeUnit.SECONDS)
                                .readTimeout(10, TimeUnit.SECONDS)
                                .writeTimeout(10, TimeUnit.SECONDS)
                                .build();

                        Glide.get(requireContext()).getRegistry().replace(
                                GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
                        );

                        Glide.with(requireContext())
                                .load(driverPfpUrl)
                                .listener(new RequestListener<Drawable>() {
                                    @Override
                                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                        Log.e("GlideError", "Failed to load image", e);
                                        return false; // Returning false to let Glide handle the error case
                                    }

                                    @Override
                                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                        return false; // Returning false to let Glide handle the success case
                                    }
                                })
                                .into(driverProfileIV);



                        driverFullNameTV.setText(driver.getPersonalInfo().getFullName());
                        driverPhoneNumberTV.setText(driver.getPersonalInfo().getPhoneNumber());

                        viewPager.setAdapter(new ProfilePagerAdapter(requireActivity(), driver));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle possible errors
                    }
                });

        settingsBtn.setOnClickListener(view1 -> {
            startActivity(new Intent(getActivity(), Settings.class));
        });

        // save default text color for reset
        defTextColor = detailsBtn.getTextColors();

        // Set tabWidth based on the width of item1 (assuming item1 and item2 have equal widths)
        performanceBtn.post(() -> {
            tabWidth = performanceBtn.getWidth();
            // Set the initial underline width
            ViewGroup.LayoutParams params = underline.getLayoutParams();
            params.width = tabWidth;
            underline.setLayoutParams(params);
        });

        // Set item1 as the default selected item
        selectTab(performanceBtn, true);

        // Set click listeners for both tabs
        performanceBtn.setOnClickListener(this);
        detailsBtn.setOnClickListener(this);


        // disable swipe by setting a custom callback
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                viewPager.setUserInputEnabled(false);
            }
        });

        return view;
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.performance_button) {
            selectTab(performanceBtn, true);
            selectTab(detailsBtn, false);
            viewPager.setCurrentItem(0); // Set ViewPager to performance page
            animateUnderline(0); // Move underline to performance tab
        } else if (view.getId() == R.id.details_button) {
            selectTab(performanceBtn, false);
            selectTab(detailsBtn, true);
            viewPager.setCurrentItem(1); // Set ViewPager to details page
            animateUnderline(tabWidth); // Move underline to details tab
        }
    }

    // Method to handle tab selection
    private void selectTab(TextView tab, boolean isSelected) {
        if (isSelected) {
            tab.setTextColor(getResources().getColor(R.color.light_purple));
            tab.setTypeface(null, Typeface.BOLD);
        } else {
            tab.setTextColor(defTextColor); // Reset to default color
            tab.setTypeface(null, Typeface.NORMAL);
        }
    }

    // Method to animate the underline between tabs
    private void animateUnderline(int toX) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(underline, "translationX", toX);
        animator.setDuration(300); // Animation duration
        animator.start();
    }

}