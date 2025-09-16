package com.example.driver;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;

public class CustomerViewDriverProfile extends AppCompatActivity {

    private Driver driver;
    ImageView driverPfpIV, star1IV, star2IV, star3IV, star4IV, star5IV;
    String driverPfpUrl;
    TextView driverFullNameTV, driverPhoneNumTV, driverVehicleTV, driverTotalDeliveriesTV, driverYearsOfExperienceTV, reviewsRateTV, ratingsNumberTV, noReviewsYetTV;
    RecyclerView customersReviewsRV;

    List<ReviewData> reviewDataList;
    CustomerReviewsAdapter reviewsAdapter;

    DatabaseReference driverReviewsDatabaseRef;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_view_driver_profile);

        driver = getIntent().getParcelableExtra("driver");

        // Check if driver is null to avoid NullPointerException
        if (driver == null) {
            Toast.makeText(this, "Failed to load driver profile", Toast.LENGTH_SHORT).show();
            finish(); // Close the activity if couldn't load driver profile
            return;
        }

        // initialize all admin_view_applicant_request.xml elements
        driverPfpIV = findViewById(R.id.img_driver_profile_picture);
        driverFullNameTV = findViewById(R.id.tv_driver_full_name);
        driverPhoneNumTV = findViewById(R.id.tv_driver_phone_number);
        driverVehicleTV = findViewById(R.id.tv_driver_vehicle);
        driverTotalDeliveriesTV = findViewById(R.id.tv_total_deliveries);
        driverYearsOfExperienceTV = findViewById(R.id.tv_driver_years_of_experience);
        star1IV = findViewById(R.id.star1);
        star2IV = findViewById(R.id.star2);
        star3IV = findViewById(R.id.star3);
        star4IV = findViewById(R.id.star4);
        star5IV = findViewById(R.id.star5);
        reviewsRateTV = findViewById(R.id.stars_reviews_rate);
        ratingsNumberTV = findViewById(R.id.reviews_number);
        noReviewsYetTV = findViewById(R.id.tv_no_reviews_from_customers_yet);
        customersReviewsRV = findViewById(R.id.list_view_customers_reviews);

        // set values to all applicant info in admin_view_applicant_request.xml
        driverPfpUrl = driver.getPersonalInfo().getProfilePictureURLFile();
        Log.d("ProfilePictureURL", "URL: " + driverPfpUrl);
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();

        Glide.get(this).getRegistry().replace(
                GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
        );

        Glide.with(this)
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
                .into(driverPfpIV);

        String fullNameStr = driver.getPersonalInfo().getFirstName() + " " + driver.getPersonalInfo().getLastName();
        driverFullNameTV.setText(fullNameStr);
        driverPhoneNumTV.setText(driver.getPersonalInfo().getPhoneNumber());
        driverVehicleTV.setText(driver.getPersonalInfo().getVehicleType() + " - " + driver.getPersonalInfo().getVehicleMake());
        driverTotalDeliveriesTV.setText(driver.getPerformanceInfo().getTotalDeliveries());
        String xp = driver.getPersonalInfo().getYearsOfExperience();
        String years = xp.replaceAll(" years", "");
        driverYearsOfExperienceTV.setText(years);
        reviewsRateTV.setText(driver.getPerformanceInfo().getRatingAverage());

        // Parse the rating and round to the nearest half
        double rating = Double.parseDouble(reviewsRateTV.getText().toString());
        int roundedRating = (int) Math.round(rating * 2);
        Log.d("rating - roundedRating", rating + " " + roundedRating);
        ImageView[] stars = {star1IV, star2IV, star3IV, star4IV, star5IV};

        // Set the stars based on the rounded rating
        for (int i = 0; i < stars.length; i++) {
            if (roundedRating >= (i + 1) * 2) {
                stars[i].setImageResource(R.drawable.star_filled); // Full star
            } else if (roundedRating == (i * 2 + 1)) {
                stars[i].setImageResource(R.drawable.star_half_full); // Half star
            } else {
                stars[i].setImageResource(R.drawable.star_bordered); // Empty star
            }
        }

        ratingsNumberTV.setText(driver.getPerformanceInfo().getTotalNumberOfRatings());

        customersReviewsRV.setLayoutManager(new LinearLayoutManager(this));
        reviewDataList = new ArrayList<>();
        reviewsAdapter = new CustomerReviewsAdapter(this, reviewDataList);
        customersReviewsRV.setAdapter(reviewsAdapter);

        driverReviewsDatabaseRef = FirebaseDatabase.getInstance().getReference("Drivers").child(driver.getGeneralInfo().getId()).child("performanceInfo/customersReviews");
        auth = FirebaseAuth.getInstance();

        LoadCustomersReviews();
    }

    private void LoadCustomersReviews() {
        // Retrieve pending and active order IDs for the current customer
        Log.d("driverId", driver.getGeneralInfo().getId());
        driverReviewsDatabaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewDataList.clear();
                for (DataSnapshot orderIdSnapshot : snapshot.getChildren()) {
                    ReviewData reviewData = orderIdSnapshot.getValue(ReviewData.class);
                    if (reviewData != null && reviewData.getCustomerReview() != null && !reviewData.getCustomerReview().isEmpty()) { //if i wanted to only view the customers who only provided comments && reviewData.getCustomerReview() != null && !reviewData.getCustomerReview().isEmpty()) {
                        reviewDataList.add(reviewData);
                        reviewsAdapter.notifyDataSetChanged();
                        updateNoOrdersText();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void updateNoOrdersText() {
        if (reviewDataList.isEmpty()) {
            noReviewsYetTV.setVisibility(View.VISIBLE);
        } else {
            noReviewsYetTV.setVisibility(View.GONE);
        }
    }

}
