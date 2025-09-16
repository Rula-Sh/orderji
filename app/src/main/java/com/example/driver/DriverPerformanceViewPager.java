package com.example.driver;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DriverPerformanceViewPager extends Fragment {

    TextView todayTotalDeliveriesTV, todayTotalEarningsTV, todayTotalHoursWorkedTV,
            lastWeekTotalDeliveriesTV, lastWeekTotalEarningsTV, lastWeekTotalHoursWorkedTV,
            lastMonthTotalDeliveriesTV, lastMonthTotalEarningsTV, lastMonthTotalHoursWorkedTV,
            customersRatingsTV, totalCustomersRatingsTV, deliveriesCompletionRateTV,
            avgDeliveriesDeliveryDurationTV, OnTimeDeliveryRateTV, noReviewsYetTV;
    ImageView star1IV, star2IV, star3IV, star4IV, star5IV;
    RecyclerView customersReviewsRV;
    List<ReviewData> reviewDataList;
    CustomerReviewsAdapter  reviewsAdapter;
    DatabaseReference driverReviewsDatabaseRef;
    FirebaseAuth auth;
    Driver driver;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.driver_profile_performance_viewpager, container, false);

        todayTotalDeliveriesTV= view.findViewById(R.id.tv_today_deliveries);
        todayTotalEarningsTV= view.findViewById(R.id.tv_today_earnings);
        todayTotalHoursWorkedTV= view.findViewById(R.id.tv_today_hours_worked);
        lastWeekTotalDeliveriesTV= view.findViewById(R.id.tv_week_deliveries);
        lastWeekTotalEarningsTV= view.findViewById(R.id.tv_week_earnings);
        lastWeekTotalHoursWorkedTV = view.findViewById(R.id.tv_week_hours_worked);
        lastMonthTotalDeliveriesTV= view.findViewById(R.id.tv_month_deliveries);
        lastMonthTotalEarningsTV= view.findViewById(R.id.tv_month_earnings);
        lastMonthTotalHoursWorkedTV= view.findViewById(R.id.tv_month_hours_worked);
        star1IV = view.findViewById(R.id.star1);
        star2IV = view.findViewById(R.id.star2);
        star3IV = view.findViewById(R.id.star3);
        star4IV = view.findViewById(R.id.star4);
        star5IV = view.findViewById(R.id.star5);
        customersRatingsTV= view.findViewById(R.id.stars_reviews_rate);
        totalCustomersRatingsTV= view.findViewById(R.id.reviews_number);
        deliveriesCompletionRateTV= view.findViewById(R.id.tv_delivery_completion_rate);
        OnTimeDeliveryRateTV = view.findViewById(R.id.tv_on_time_delivery_rate);
        avgDeliveriesDeliveryDurationTV = view.findViewById(R.id.tv_avg_delivery_duration);
        customersReviewsRV= view.findViewById(R.id.lv_customers_reviews);
        noReviewsYetTV= view.findViewById(R.id.tv_no_reviews_from_customers_yet);

//        Bundle args = getArguments();
//        if (args != null){
//            todayTotalDeliveriesTV.setText(args.getString("driverTodayDeliveries"));
//            todayTotalEarningsTV.setText(args.getString("driverTodayEarnings"));
//            todayTotalHoursWorkedTV.setText(args.getString("driverTodayHoursWorked"));
//            lastWeekTotalDeliveriesTV.setText(args.getString("driverLastWeekDeliveries"));
//            lastWeekTotalEarningsTV.setText(args.getString("driverLastWeekTotalEarnings"));
//            lastWeekTotalHoursWorkedTV.setText(args.getString("driverLastWeekHoursWorked"));
//            lastMonthTotalDeliveriesTV.setText(args.getString("driverLastMonthDeliveries"));
//            lastMonthTotalEarningsTV.setText(args.getString("driverLastMonthTotalEarnings"));
//            lastMonthTotalHoursWorkedTV.setText(args.getString("driverLastMonthHoursWorked"));
//
//            customersRatingsTV.setText(args.getString("driverRatingAverage"));
//            totalCustomersRatingsTV.setText(args.getString("driverTotalNumberOfRatings"));
//            deliveriesAcceptanceRateTV.setText(args.getString("driverAcceptanceRate"));
//            deliveriesCompletionRateTV.setText(args.getString("driverCompletionRate"));
//            avgDeliveriesDeliveryDurationTV.setText(args.getString("driverAvgDeliveryDuration"));
//            avgDeliveriesOnTimeDeliveryTV.setText(args.getString("driverAvgOnTimeDelivery"));
//        }

        if (getArguments() != null){
            driver = getArguments().getParcelable("driver"); // Or getSerializable
            customersRatingsTV.setText(driver.getPerformanceInfo().getRatingAverage());
            totalCustomersRatingsTV.setText(driver.getPerformanceInfo().getTotalNumberOfRatings());
        }

        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("Orders");
        DatabaseReference deliveredRef = ordersRef.child("delivered");
        DatabaseReference activeRef = ordersRef.child("active"); // Assuming active orders are in this path

// List to store all orders, both active and delivered
        List<Map<String, String>> orders = new ArrayList<>();

// Fetch delivered orders
        deliveredRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    orders.add((Map<String, String>) orderSnapshot.getValue());
                }

                // After delivered orders are fetched, fetch active orders
                activeRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                            orders.add((Map<String, String>) orderSnapshot.getValue());
                        }

                        // Now that both active and delivered orders are combined, calculate and display statistics
                        String driverId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                        Log.d("driverId", driverId);
                        Log.d("orders", String.valueOf(orders));

                        // Calculate and display statistics
                        calculateDriverStatistics(driverId, orders);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Firebase", "Error fetching active orders", error.toException());
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error fetching delivered orders", error.toException());
            }
        });


        // Parse the rating and round to the nearest half
        double rating = Double.parseDouble(customersRatingsTV.getText().toString());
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

        customersReviewsRV.setLayoutManager(new LinearLayoutManager(requireContext()));
        reviewDataList = new ArrayList<>();
        reviewsAdapter = new CustomerReviewsAdapter(requireContext(), reviewDataList);
        customersReviewsRV.setAdapter(reviewsAdapter);

        auth = FirebaseAuth.getInstance();
        String driverId = auth.getCurrentUser().getUid();
        driverReviewsDatabaseRef = FirebaseDatabase.getInstance().getReference("Drivers").child(driverId).child("performanceInfo/customersReviews");
        driverReviewsDatabaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewDataList.clear();
                for (DataSnapshot reviewSnapshot : snapshot.getChildren()) {
                    ReviewData reviewData = reviewSnapshot.getValue(ReviewData.class);
                    if (reviewData != null && reviewData.getCustomerReview() != null && !reviewData.getCustomerReview().isEmpty()) { //if i wanted to only view the customers who only provided comments && reviewData.getCustomerReview() != null && !reviewData.getCustomerReview().isEmpty()) {
                        reviewDataList.add(reviewData);
                        reviewsAdapter.notifyDataSetChanged();
                        updateNoOrdersText();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
            }
        });


        return view;
    }

    private void calculateDriverStatistics(String driverId, List<Map<String, String>> orders) {
        int totalOrders = 0; // Includes both completed and active orders
        int completedOrders = 0; // Only delivered orders
        int onTimeDeliveries = 0; // Delivered on time
        double totalDeliveryDuration = 0; // Sum of delivery durations
        int todayDeliveries = 0, lastWeekDeliveries = 0, lastMonthDeliveries = 0;
        double todayEarnings = 0, lastWeekEarnings = 0, lastMonthEarnings = 0;
        double todayHours = 0, lastWeekHours = 0, lastMonthHours = 0;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();

        for (Map<String, String> order : orders) {
            if (!driverId.equals(order.get("driverId"))) {
                continue; // Skip orders not assigned to this driver
            }

            String status = order.get("status");
            if ("delivered".equals(status) || "active".equals(status)) {
                totalOrders++; // Count all completed and active orders
            }

            if ("delivered".equals(status)) {
                completedOrders++; // Only count delivered orders

                String dateFinishedString = order.get("dateFinished");
                String dateAcceptedString = order.get("dateAccepted");
                String deliveryTimeLimit = order.get("deliveryTimeLimit");

                if (dateFinishedString != null && dateAcceptedString != null) {
                    LocalDateTime dateAccepted = LocalDateTime.parse(dateAcceptedString, formatter);
                    LocalDateTime dateFinished = LocalDateTime.parse(dateFinishedString, formatter);
                    Duration deliveryDuration = Duration.between(dateAccepted, dateFinished);
                    double hoursTaken = deliveryDuration.toMinutes() / 60.0; // Convert to hours

                    totalDeliveryDuration += hoursTaken;

                    // Check if the delivery was on time
                    if (isDeliveryOnTime(hoursTaken, deliveryTimeLimit)) {
                        onTimeDeliveries++;
                    }

                    long daysSinceFinished = Duration.between(dateFinished, now).toDays();
                    //when it was if else, the today performance was not included in the last week and last month
                    if (daysSinceFinished == 0) {
                        todayDeliveries++;
                        todayEarnings += Double.parseDouble(order.get("cost"));
                        todayHours += hoursTaken;
                    }
                    if (daysSinceFinished <= 7) {
                        lastWeekDeliveries++;
                        lastWeekEarnings += Double.parseDouble(order.get("cost"));
                        lastWeekHours += hoursTaken;
                    }
                    if (daysSinceFinished <= 30) {
                        lastMonthDeliveries++;
                        lastMonthEarnings += Double.parseDouble(order.get("cost"));
                        lastMonthHours += hoursTaken;
                    }
                }
            }
        }

        // Completion rate based on all active and delivered orders
        double completionRate = totalOrders == 0 ? 0 : (completedOrders / (double) totalOrders) * 100;

        // On-time delivery rate
        double onTimeDeliveryRate = completedOrders == 0 ? 0 : (onTimeDeliveries / (double) completedOrders) * 100;

        // Average delivery duration
        double avgDeliveryDuration = completedOrders == 0 ? 0 : totalDeliveryDuration / completedOrders;

        // Update UI with calculated values
        todayTotalDeliveriesTV.setText(String.valueOf(todayDeliveries));
        todayTotalEarningsTV.setText(String.format("%.1f", todayEarnings));
        todayTotalHoursWorkedTV.setText(String.format("%.1f", todayHours));
        lastWeekTotalDeliveriesTV.setText(String.valueOf(lastWeekDeliveries));
        lastWeekTotalEarningsTV.setText(String.format("%.1f", lastWeekEarnings));
        lastWeekTotalHoursWorkedTV.setText(String.format("%.1f", lastWeekHours));
        lastMonthTotalDeliveriesTV.setText(String.valueOf(lastMonthDeliveries));
        lastMonthTotalEarningsTV.setText(String.format("%.1f", lastMonthEarnings));
        lastMonthTotalHoursWorkedTV.setText(String.format("%.1f", lastMonthHours));
        deliveriesCompletionRateTV.setText(String.format("%.1f%%", completionRate));
        avgDeliveriesDeliveryDurationTV.setText(String.format("%.1f h", avgDeliveryDuration));
        OnTimeDeliveryRateTV.setText(String.format("%.1f%%", onTimeDeliveryRate));
    }

    private boolean isDeliveryOnTime(double hoursTaken, String deliveryTimeLimit) {
        if (deliveryTimeLimit == null || deliveryTimeLimit.isEmpty()) {
            return false; // Assume not on time if no limit specified
        }

        try {
            if (deliveryTimeLimit.endsWith("h")) {
                double limit = Double.parseDouble(deliveryTimeLimit.replace("h", ""));
                return hoursTaken <= limit;
            } else if (deliveryTimeLimit.endsWith("d")) {
                double limit = Double.parseDouble(deliveryTimeLimit.replace("d", "")) * 24; // Convert days to hours
                return hoursTaken <= limit;
            }
        } catch (NumberFormatException e) {
            Log.e("DeliveryTimeLimit", "Invalid format for deliveryTimeLimit: " + deliveryTimeLimit, e);
        }

        return false;
    }


    // Helper method to calculate hours worked for an order
    private double calculateHoursWorked(Map<String, String> order, DateTimeFormatter formatter) {
        String dateAcceptedString = order.get("dateAccepted");
        String dateFinishedString = order.get("dateFinished");

        if (dateAcceptedString == null || dateFinishedString == null) {
            return 0; // Return 0 hours if either date is missing
        }

        LocalDateTime dateAccepted = LocalDateTime.parse(dateAcceptedString, formatter);
        LocalDateTime dateFinished = LocalDateTime.parse(dateFinishedString, formatter);

        Duration duration = Duration.between(dateAccepted, dateFinished);
        return duration.toMinutes() / 60.0; // Convert minutes to hours
    }


    private void updateNoOrdersText() {
        if (reviewDataList.isEmpty()) {
            noReviewsYetTV.setVisibility(View.VISIBLE);
        } else {
            noReviewsYetTV.setVisibility(View.GONE);
        }
    }
}
