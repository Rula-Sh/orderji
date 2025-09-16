package com.example.driver;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Objects;

public class CustomerOrderDetailsActivity extends AppCompatActivity implements OnMapReadyCallback {

    TextView dateCreatedTV, dateAcceptedTV, deliveryDescriptionTV, deliveryTypeTV, fromLocationATV, toLocation2ATV,
            toLocation3ATV, toLocation4ATV, toLocationBTV, orderContentsTV, orderWeightTV,
            paymentMethodTV, statusTV, driverFullNameTV, driverPhoneNumberTV, costTV;
    Button cancelOrderBtn, makePaymentBtn, addReviewBtn;
    Intent intent;

    LinearLayout driverFullNameLL, driverPhoneNumLL, costLL, dateAcceptedLL;
    GoogleMap myMap;
    String fromCoordinates, toCoordinates;
    String customerProfilePictureURLFile;
    FirebaseAuth auth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        statusTV = findViewById(R.id.tv_order_status);
        deliveryTypeTV = findViewById(R.id.tv_delivery_type);
        orderContentsTV = findViewById(R.id.tv_order_contents);
        orderWeightTV = findViewById(R.id.tv_order_weight);
        dateCreatedTV = findViewById(R.id.tv_order_date_created);
        dateAcceptedTV = findViewById(R.id.tv_order_date_accepted);
        fromLocationATV = findViewById(R.id.tv_from_location_a);
        toLocation2ATV = findViewById(R.id.tv_to_location_a2);
        toLocation3ATV = findViewById(R.id.tv_to_location_a3);
        toLocation4ATV = findViewById(R.id.tv_to_location_a4);
        toLocationBTV = findViewById(R.id.tv_to_location_b);
        paymentMethodTV = findViewById(R.id.tv_payment_method);
        driverFullNameLL = findViewById(R.id.layout_driver);
        driverFullNameTV = findViewById(R.id.tv_driver_full_name);
        driverPhoneNumLL = findViewById(R.id.layout_driver_num);
        driverPhoneNumberTV = findViewById(R.id.tv_driver_phone_num);
        costLL = findViewById(R.id.layout_order_cost);
        costTV = findViewById(R.id.tv_order_cost);
        dateAcceptedLL = findViewById(R.id.layout_date_accepted);
        deliveryDescriptionTV = findViewById(R.id.tv_delivery_description);
        cancelOrderBtn = findViewById(R.id.btn_cancel_order);
        makePaymentBtn = findViewById(R.id.btn_make_payment);
        addReviewBtn = findViewById(R.id.btn_add_review);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.delivery_map_view);
        assert mapFragment != null;
        mapFragment.getMapAsync(this);

        // Retrieve data from the Intent
        intent = getIntent();
        dateCreatedTV.setText(intent.getStringExtra("dateCreated"));
        dateAcceptedTV.setText(intent.getStringExtra("dateAccepted"));
        orderContentsTV.setText(intent.getStringExtra("orderContents"));
        orderWeightTV.setText(intent.getStringExtra("orderWeight"));
        deliveryTypeTV.setText(intent.getStringExtra("deliveryType"));
        fromLocationATV.setText(intent.getStringExtra("fromLocationA"));
        toLocation2ATV.setText(intent.getStringExtra("toLocation2A"));
        toLocation3ATV.setText(intent.getStringExtra("toLocation3A"));
        toLocation4ATV.setText(intent.getStringExtra("toLocation4A"));
        toLocationBTV.setText(intent.getStringExtra("toLocationB"));
        paymentMethodTV.setText(intent.getStringExtra("paymentMethod"));
        statusTV.setText(intent.getStringExtra("status"));
        driverFullNameTV.setText(intent.getStringExtra("driverFullName"));
        driverPhoneNumberTV.setText(intent.getStringExtra("driverPhoneNumber"));
        deliveryDescriptionTV.setText(intent.getStringExtra("deliveryDescription"));
        costTV.setText(intent.getStringExtra("cost"));
        fromCoordinates = intent.getStringExtra("fromCoordinates");
        toCoordinates = intent.getStringExtra("toCoordinates");

        if (Objects.equals(intent.getStringExtra("status"), "pending")) {
            driverFullNameLL.setVisibility(View.GONE);
            driverPhoneNumLL.setVisibility(View.GONE);
            costLL.setVisibility(View.GONE);
            dateAcceptedLL.setVisibility(View.GONE);
        } else if (Objects.equals(intent.getStringExtra("status"), "active") || Objects.equals(intent.getStringExtra("status"), "delivered")) {

            if (Objects.equals(intent.getStringExtra("status"), "active") && paymentMethodTV.getText().toString().equals("Online")) {
                makePaymentBtn.setVisibility(View.VISIBLE);
            }

            if (Objects.equals(intent.getStringExtra("status"), "delivered")) {
                cancelOrderBtn.setVisibility(View.GONE);
                addReviewBtn.setVisibility(View.VISIBLE);
            }

            driverFullNameLL.setVisibility(View.VISIBLE);
            driverPhoneNumLL.setVisibility(View.VISIBLE);
            costLL.setVisibility(View.VISIBLE);
            dateAcceptedLL.setVisibility(View.VISIBLE);
        }

        cancelOrderBtn.setOnClickListener(view -> CancelOrder());



        addReviewBtn.setOnClickListener(v -> openReviewDialog());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        Log.d("fromCoordinates", fromCoordinates);
        Log.d("toCoordinates", toCoordinates);

        // LatLng for the locations
        String[] fromLatLng = fromCoordinates.split(",");
        String[] toLatLng = toCoordinates.split(",");

        LatLng fromLocation = new LatLng(Double.parseDouble(fromLatLng[0]), Double.parseDouble(fromLatLng[1]));
        LatLng toLocation = new LatLng(Double.parseDouble(toLatLng[0]), Double.parseDouble(toLatLng[1]));

        // Add markers to the map
        googleMap.addMarker(new MarkerOptions().position(fromLocation).title("Start Location"));
        googleMap.addMarker(new MarkerOptions().position(toLocation).title("Destination"));

        // Create a LatLngBounds.Builder to include both markers
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        builder.include(fromLocation);
        builder.include(toLocation);

        // Create the LatLngBounds from the builder
        LatLngBounds bounds = builder.build();

        // Set the camera to the bounds, with some padding around the markers
        int padding = 100; // In pixels
        CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngBounds(bounds, padding);
        myMap.animateCamera(cameraUpdate);
//            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
//                    ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, FINE_PERMISSION_CODE);
//                return;
//            }

        //myMap.setMyLocationEnabled(true);

        myMap.getUiSettings().setZoomControlsEnabled(true);
        myMap.getUiSettings().setCompassEnabled(true);
        myMap.getUiSettings().setMapToolbarEnabled(false);

    }

    public void CancelOrder() {

        String status = intent.getStringExtra("status");
        String orderId = intent.getStringExtra("orderId");
        String customerId = intent.getStringExtra("customerId");
        String driverId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();

        // Create references to the necessary paths in the database
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("Orders");
        DatabaseReference customersRef = FirebaseDatabase.getInstance().getReference("Customers");
        DatabaseReference driversRef = FirebaseDatabase.getInstance().getReference("Drivers");

        assert status != null;
        String sourceNode = status.equals("pending") ? "pending" : "active"; //ternary operator or conditional (ternary) operator

        assert orderId != null;
        ordersRef.child(sourceNode).child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Get deliveryData and move it to the canceled node
                    DeliveryData deliveryData = dataSnapshot.getValue(DeliveryData.class);
                    if (deliveryData != null) {

                        LocalDateTime currentDateTime = LocalDateTime.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        String formattedDateTime = currentDateTime.format(formatter);

                        deliveryData.setStatus("canceled");

                        // Set the delivery data in the canceled node
                        ordersRef.child("canceled").child(orderId).setValue(deliveryData).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // Update only specific fields (driverId and dateAccepted) under the active order
                                ordersRef.child("canceled").child(orderId).child("dateCanceled").setValue(formattedDateTime).addOnCompleteListener(task1 -> {
                                    if (task1.isSuccessful()) {
                                        Log.d("Log", "dateCanceled added successfully");
                                    }
                                });
                            }
                        });

                        // Remove the deliveryData from the source node
                        ordersRef.child(sourceNode).child(orderId).removeValue();

                        // Update customer Source Node
                        assert customerId != null;
                        String customerSourceNode = status.equals("pending") ? "pendingOrders" : "activeOrders";
                        customersRef.child(customerId).child(customerSourceNode).child(orderId).removeValue();
                        customersRef.child(customerId).child("canceledOrders").child(orderId).setValue(true);

                        // Update driver Source Node
                        String driverSourceNode = status.equals("pending") ? "pendingDeliveries" : "activeDeliveries";
                        driversRef.child(driverId).child(driverSourceNode).child(orderId).removeValue();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors
            }
        });

        // Update UI or navigate to another activity if needed
        Toast.makeText(CustomerOrderDetailsActivity.this, "Order Canceled", Toast.LENGTH_SHORT).show();
        finish(); // Or navigate to another screen
    }

    private void openReviewDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.custom_dialog_provide_review, null);

        ImageView star1 = dialogView.findViewById(R.id.star1);
        ImageView star2 = dialogView.findViewById(R.id.star2);
        ImageView star3 = dialogView.findViewById(R.id.star3);
        ImageView star4 = dialogView.findViewById(R.id.star4);
        ImageView star5 = dialogView.findViewById(R.id.star5);

        final int[] rating = {-1};

        star1.setOnClickListener(v -> setRatingStars(1, star1, star2, star3, star4, star5, rating));
        star2.setOnClickListener(v -> setRatingStars(2, star1, star2, star3, star4, star5, rating));
        star3.setOnClickListener(v -> setRatingStars(3, star1, star2, star3, star4, star5, rating));
        star4.setOnClickListener(v -> setRatingStars(4, star1, star2, star3, star4, star5, rating));
        star5.setOnClickListener(v -> setRatingStars(5, star1, star2, star3, star4, star5, rating));

        EditText customerCommentET = dialogView.findViewById(R.id.et_customer_comment_on_service);

        auth = FirebaseAuth.getInstance();
        String driverId = intent.getStringExtra("driverId");
        String orderId = intent.getStringExtra("orderId");
        DatabaseReference driversRef = FirebaseDatabase.getInstance().getReference("Drivers");

        assert driverId != null;
        assert orderId != null;
        driversRef.child(driverId).child("performanceInfo/customersReviews").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {

                    String existingRating = snapshot.child("customerRating").getValue(String.class);
                    if (existingRating != null) {
                        int existingRatingValue = Integer.parseInt(existingRating);
                        setRatingStars(existingRatingValue, star1, star2, star3, star4, star5, rating);
                    }

                    String existingComment = snapshot.child("customerReview").getValue(String.class);
                    if (existingComment != null) {
                        customerCommentET.setText(existingComment);
                    }
                } else {
                    Log.d("FirebaseValue", "ReviewData data not found!");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", error.getMessage());
            }
        });

        builder.setView(dialogView);

        builder.setPositiveButton("send", (dialog, which) -> {
            String review = customerCommentET.getText().toString();
            if (rating[0] == -1) {
                Toast.makeText(this, "Please rate our service first.", Toast.LENGTH_SHORT).show();
            } else {
                if (review.isEmpty()) {
                    saveReview(rating[0], null);
                    dialog.dismiss(); // Close the dialog
                } else {
                    saveReview(rating[0], review);
                    dialog.dismiss(); // Close the dialog
                }
                Toast.makeText(this, "review sent", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void setRatingStars(int selectedRating, ImageView star1, ImageView star2, ImageView star3, ImageView star4, ImageView star5, int[] rating) {
        // Fill stars up to the selected rating
        star1.setImageResource(selectedRating >= 1 ? R.drawable.star_filled : R.drawable.star_bordered);
        star2.setImageResource(selectedRating >= 2 ? R.drawable.star_filled : R.drawable.star_bordered);
        star3.setImageResource(selectedRating >= 3 ? R.drawable.star_filled : R.drawable.star_bordered);
        star4.setImageResource(selectedRating >= 4 ? R.drawable.star_filled : R.drawable.star_bordered);
        star5.setImageResource(selectedRating >= 5 ? R.drawable.star_filled : R.drawable.star_bordered);
        rating[0] = selectedRating;
    }

    private void saveReview(int customerRating, String customerComment) {
        auth = FirebaseAuth.getInstance();
        String driverId = intent.getStringExtra("driverId");
        String customerId = intent.getStringExtra("customerId");
        String orderId = intent.getStringExtra("orderId");
        String customerFullName = intent.getStringExtra("customerFullName");
        DatabaseReference driversRef = FirebaseDatabase.getInstance().getReference("Drivers");
        DatabaseReference customersRef = FirebaseDatabase.getInstance().getReference("Customers").child(customerId);

        LocalDateTime currentDateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDateTime = currentDateTime.format(formatter);

        assert driverId != null;
        assert orderId != null;
        driversRef.child(driverId).child("performanceInfo/customersReviews").child(orderId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        // get customer review if he did review before
                        final double[] oldRating = {0};
                        final String[] oldComment = {null};
                        boolean reviewedBefore = snapshot.exists();

                        if (reviewedBefore) {
                            oldRating[0] = Double.parseDouble(snapshot.child("customerRating").getValue(String.class));
                            oldComment[0] = snapshot.child("customerReview").getValue(String.class);
                        }

                        customersRef.child("personalInfo/profilePictureURLFile").addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                customerProfilePictureURLFile = snapshot.getValue(String.class);

                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {

                            }
                        });

                        // review data
                        HashMap<String, String> customerReviewData = new HashMap<>();
                        customerReviewData.put("reviewDate", formattedDateTime);
                        customerReviewData.put("customerId", customerId);
                        customerReviewData.put("orderId", orderId);
                        customerReviewData.put("customerFullName", customerFullName);
                        customerReviewData.put("customerRating", String.valueOf(customerRating));
                        if (customerComment != null) {
                            customerReviewData.put("customerReview", customerComment);
                        }
                        if (customerProfilePictureURLFile != null){
                            customerReviewData.put("customerProfilePictureURLFile", customerProfilePictureURLFile);
                        }

                        // save the review
                        driversRef.child(driverId).child("performanceInfo/customersReviews").child(orderId).setValue(customerReviewData)
                                .addOnSuccessListener(aVoid -> driversRef.child(driverId).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @SuppressLint("DefaultLocale")
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (snapshot.exists()) {
                                            int totalNumberOfRatings = Integer.parseInt(snapshot.child("performanceInfo/totalNumberOfRatings").getValue(String.class));
                                            double ratingAverage = Double.parseDouble(snapshot.child("performanceInfo/ratingAverage").getValue(String.class));
                                            int totalNumberOfComments = Integer.parseInt(snapshot.child("performanceInfo/totalNumberOfComments").getValue(String.class));

                                            double oldTotalRating = ratingAverage * totalNumberOfRatings;
                                            double newTotalRating;


                                            if (reviewedBefore) {
                                                // if the user is updating his rating
                                                newTotalRating = oldTotalRating - oldRating[0] + customerRating;
                                            } else {
                                                // if the user is rating for the first time
                                                newTotalRating = oldTotalRating + customerRating;
                                                totalNumberOfRatings++;
                                            }

                                            // Update rating average
                                            ratingAverage = newTotalRating / totalNumberOfRatings;

                                            if (reviewedBefore) {
                                                //if the user is updating his comment
                                                if (oldComment[0] == null && customerComment != null) {
                                                    totalNumberOfComments++;
                                                } else if (oldComment[0] != null && customerComment == null) {
                                                    totalNumberOfComments--;
                                                }
                                            } else {
                                                if (customerComment != null) {
                                                    totalNumberOfComments++;
                                                }
                                            }

                                            // Save updated values to Firebase
                                            driversRef.child(driverId).child("performanceInfo/totalNumberOfRatings").setValue(String.valueOf(totalNumberOfRatings));
                                            driversRef.child(driverId).child("performanceInfo/ratingAverage").setValue(String.format("%.1f", ratingAverage));
                                            driversRef.child(driverId).child("performanceInfo/totalNumberOfComments").setValue(String.valueOf(totalNumberOfComments));
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        Log.e("FirebaseError", error.getMessage());
                                    }
                                }))
                                .addOnFailureListener(e -> Log.e("Firebase", "Error adding review data", e));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("FirebaseError", error.getMessage());
                    }
                });
    }

}

//in old code:
//        String title = getIntent().getStringExtra("title");
//        String description = getIntent().getStringExtra("description");
//        boolean isOrderCanceled = getIntent().getBooleanExtra("isOrderCanceled", false);
//
//        orderTitleTV.setText(title);
//        orderDescriptionTV.setText(description);
//
//        // Show or hide the Finish button based on whether the delivery is finished
//        if (isOrderCanceled) {
//            cancelOrderBtn.setVisibility(View.GONE);
//        } else {
//            cancelOrderBtn.setVisibility(View.VISIBLE);
//            cancelOrderBtn.setOnClickListener(v -> {
//                // Mark the delivery as finished and go back to the list
//                finishDelivery();
//            });
//        }

//    private void finishDelivery() {
//        // Return the position of the delivery to be moved
//        Intent resultIntent = new Intent();
//        resultIntent.putExtra("position", getIntent().getIntExtra("position", -1));
//        setResult(RESULT_OK, resultIntent);
//        finish(); // Close the activity
//    }
