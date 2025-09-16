package com.example.driver;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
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
import java.util.Objects;

public class DeliveryDetailsActivity extends AppCompatActivity implements OnMapReadyCallback {

    ScrollView SVDeliveryDetails;
    TextView deliveryStatusTV, customerNameTV, customerPhoneNumTV, requestCreatedTV, deliveryAcceptedTV,
            deliveryContentsTV, deliveryWeightTV, deliveryTypeTV, fromLocationATV, toLocation2ATV,
            toLocation3ATV, toLocation4ATV, toLocationBTV, costTV, paymentMethodTV, deliveryDescriptionTV;
    Button acceptDeliveryBtn, finishDeliveryBtn, cancelDeliveryBtn;
    LinearLayout costLL, dateAcceptedLL;
    ImageView openDirections;
    FirebaseAuth auth;
    Intent intent;
    GoogleMap myMap;

    String fromCoordinates, toCoordinates;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery_details);

        SVDeliveryDetails = findViewById(R.id.sv_delivery_details);
        deliveryStatusTV = findViewById(R.id.tv_delivery_status);
        customerNameTV = findViewById(R.id.tv_customer_full_name);
        customerPhoneNumTV = findViewById(R.id.tv_customer_phone_num);
        requestCreatedTV = findViewById(R.id.tv_request_date_created);
        deliveryAcceptedTV = findViewById(R.id.tv_delviery_date_accepted);
        deliveryContentsTV = findViewById(R.id.tv_delivery_contents);
        deliveryWeightTV = findViewById(R.id.tv_delivery_weight);
        deliveryTypeTV = findViewById(R.id.tv_delivery_type);
        fromLocationATV = findViewById(R.id.tv_from_location_a);
        toLocation2ATV = findViewById(R.id.tv_to_location_a2);
        toLocation3ATV = findViewById(R.id.tv_to_location_a3);
        toLocation4ATV = findViewById(R.id.tv_to_location_a4);
        toLocationBTV = findViewById(R.id.tv_to_location_b);
        openDirections = findViewById(R.id.ic_google_maps_directions);
        paymentMethodTV = findViewById(R.id.tv_payment_method);
        costLL = findViewById(R.id.ll_cost);
        costTV = findViewById(R.id.tv_cost);
        dateAcceptedLL = findViewById(R.id.layout_date_accepted);
        deliveryDescriptionTV = findViewById(R.id.tv_delivery_description);
        acceptDeliveryBtn = findViewById(R.id.btn_accept_delivery_request);
        finishDeliveryBtn = findViewById(R.id.btn_finish_delivery);
        cancelDeliveryBtn = findViewById(R.id.btn_cancel_delivery);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.delivery_map_view);
        mapFragment.getMapAsync(this);

        intent = getIntent();
        if (intent.getBooleanExtra("isSpecialRequest", false)) {
            int specialRequestColor = getResources().getColor(R.color.special_request, null);
            SVDeliveryDetails.setBackgroundColor(specialRequestColor);
        }
        deliveryStatusTV.setText(intent.getStringExtra("status"));
        customerNameTV.setText(intent.getStringExtra("customerFullName"));
        customerPhoneNumTV.setText(intent.getStringExtra("customerPhoneNumber"));
        requestCreatedTV.setText(intent.getStringExtra("dateCreated"));
        deliveryAcceptedTV.setText(intent.getStringExtra("dateAccepted"));
        deliveryContentsTV.setText(intent.getStringExtra("orderContents"));
        deliveryWeightTV.setText(intent.getStringExtra("orderWeight"));
        deliveryTypeTV.setText(intent.getStringExtra("deliveryType"));
        fromLocationATV.setText(intent.getStringExtra("fromLocationA"));
        toLocation2ATV.setText(intent.getStringExtra("toLocation2A"));
        toLocation3ATV.setText(intent.getStringExtra("toLocation3A"));
        toLocation4ATV.setText(intent.getStringExtra("toLocation4A"));
        toLocationBTV.setText(intent.getStringExtra("toLocationB"));
        paymentMethodTV.setText(intent.getStringExtra("paymentMethod"));
        costTV.setText(intent.getStringExtra("cost"));
        deliveryDescriptionTV.setText(intent.getStringExtra("deliveryDescription"));
        fromCoordinates = intent.getStringExtra("fromCoordinates");
        toCoordinates = intent.getStringExtra("toCoordinates");

        openDirections.setOnClickListener(v -> {
            launchGoogleMaps();
        });

        if (Objects.equals(intent.getStringExtra("status"), "pending")) {
            acceptDeliveryBtn.setVisibility(View.VISIBLE);
            finishDeliveryBtn.setVisibility(View.GONE);
            cancelDeliveryBtn.setVisibility(View.GONE);
            costLL.setVisibility(View.GONE);
            dateAcceptedLL.setVisibility(View.GONE);

            acceptDeliveryBtn.setOnClickListener(view -> openSetCostDialog());

        } else if (Objects.equals(intent.getStringExtra("status"), "active")) {
            acceptDeliveryBtn.setVisibility(View.GONE);
            finishDeliveryBtn.setVisibility(View.VISIBLE);
            cancelDeliveryBtn.setVisibility(View.VISIBLE);
            costLL.setVisibility(View.VISIBLE);
            dateAcceptedLL.setVisibility(View.VISIBLE);

            finishDeliveryBtn.setOnClickListener(view -> finishDeliveryRequest());
            cancelDeliveryBtn.setOnClickListener(view -> cancelDeliveryRequest());

        } else if (Objects.equals(intent.getStringExtra("status"), "delivered")) {
            acceptDeliveryBtn.setVisibility(View.GONE);
            finishDeliveryBtn.setVisibility(View.GONE);
            cancelDeliveryBtn.setVisibility(View.GONE);
            costLL.setVisibility(View.VISIBLE);
            dateAcceptedLL.setVisibility(View.VISIBLE);
        }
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

    public void launchGoogleMaps() {

        Intent mapsIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(intent.getStringExtra("directionsURL")));
        mapsIntent.setPackage("com.google.android.apps.maps"); // Ensure it opens in Google Maps

        // Check if Google Maps is installed
        if (mapsIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapsIntent);
        } else {
            Log.e("Error", "Google Maps app is not installed");
        }
    }

    // Method to create and show the custom dialog
    private void openSetCostDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.custom_dialog_set_price_and_accept_request, null);

        EditText dialogEditText = dialogView.findViewById(R.id.et_set_order_price);

        builder.setView(dialogView);

        builder.setPositiveButton("Accept", (dialog, which) -> {
            String cost = dialogEditText.getText().toString();
            if (!cost.isEmpty()) {
                acceptDeliveryRequest(cost);
                dialog.dismiss(); // Close the dialog
            } else {
                Toast.makeText(this, "Please set the cost before accepting.", Toast.LENGTH_LONG).show();
            }

        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void acceptDeliveryRequest(String cost) {
        String orderId = intent.getStringExtra("orderId");
        auth = FirebaseAuth.getInstance();
        String driverId = Objects.requireNonNull(auth.getCurrentUser()).getUid();
        String customerId = intent.getStringExtra("customerId");

        // Create references to the necessary paths in the database
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("Orders");
        DatabaseReference customersRef = FirebaseDatabase.getInstance().getReference("Customers");
        DatabaseReference driversRef = FirebaseDatabase.getInstance().getReference("Drivers");

        // Move order to active
        assert orderId != null;
        ordersRef.child("pending").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Get deliveryData and move it to the active node
                    DeliveryData deliveryData = dataSnapshot.getValue(DeliveryData.class);
                    if (deliveryData != null) {

                        LocalDateTime currentDateTime = LocalDateTime.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        String formattedDateTime = currentDateTime.format(formatter);

                        deliveryData.setStatus("active");

                        // Set the delivery data in the active node
                        ordersRef.child("active").child(orderId).setValue(deliveryData).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {

                                //get driver data
                                driversRef.child(driverId).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (snapshot.exists()) {
                                            // add driver data to the order
                                            String driverFullName = snapshot.child("personalInfo/firstName").getValue(String.class) + " " + snapshot.child("personalInfo/lastName").getValue(String.class);
                                            String driverPhoneNum = snapshot.child("personalInfo/phoneNumber").getValue(String.class);
                                            ordersRef.child("active").child(orderId).child("driverFullName").setValue(driverFullName);
                                            ordersRef.child("active").child(orderId).child("driverPhoneNumber").setValue(driverPhoneNum);
                                            Log.d("add driver name and phone num", "driverFullName and driverPhoneNum added successfully");
                                        } else {
                                            Log.d("FirebaseValue", "No data found!");
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        Log.e("FirebaseError", error.getMessage());
                                    }
                                });

                                ordersRef.child("active").child(orderId).child("driverId").setValue(driverId);
                                ordersRef.child("active").child(orderId).child("cost").setValue(cost);
                                intent.putExtra("cost", cost);
                                ordersRef.child("active").child(orderId).child("dateAccepted").setValue(formattedDateTime).addOnCompleteListener(task1 -> {
                                    if (task1.isSuccessful()) {
                                        Log.d("add driver Id, cost and dateAccepted", "driverId, cost and dateAccepted added successfully");
                                    }
                                });
                            }
                        });

//                                 old code when i had the notifications problem:
                                    /*if (deliveryData != null) {
                                        deliveryData.setStatus("active");
                                        ordersRef.child("active").child(orderId).setValue(deliveryData);

                                        HashMap<String, String> orderData = new HashMap<>();
                                        orderData.put("driverId", driverId);
                                        ordersRef.child("active").child(orderId).setValue(orderData).addOnCompleteListener(task -> {
                                            if (task.isSuccessful()) {
                                                Log.d("Log", "driverId added successfully");
                                            }
                                        });*/

                        // Remove the deliveryData from the pending node
                        ordersRef.child("pending").child(orderId).removeValue();

                        // Update customer’s activeOrders
                        assert customerId != null;
                        customersRef.child(customerId).child("activeOrders").child(orderId).setValue(true);
                        customersRef.child(customerId).child("pendingOrders").child(orderId).removeValue();

                        // Update driver’s activeDeliveries
                        driversRef.child(driverId).child("activeDeliveries").child(orderId).setValue(true);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors
            }
        });

        Toast.makeText(DeliveryDetailsActivity.this, "Delivery Accepted", Toast.LENGTH_SHORT).show();
        finish();
    }

    public void finishDeliveryRequest() {
        String orderId = intent.getStringExtra("orderId");
        auth = FirebaseAuth.getInstance();
        String driverId = Objects.requireNonNull(auth.getCurrentUser()).getUid();
        String customerId = intent.getStringExtra("customerId");

        // Create references to the necessary paths in the database
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("Orders");
        DatabaseReference customersRef = FirebaseDatabase.getInstance().getReference("Customers");
        DatabaseReference driversRef = FirebaseDatabase.getInstance().getReference("Drivers");

        // Move order to delivered
        assert orderId != null;
        ordersRef.child("active").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Get deliveryData and move it to the delivered node
                    DeliveryData deliveryData = dataSnapshot.getValue(DeliveryData.class);
                    if (deliveryData != null) {

                        LocalDateTime currentDateTime = LocalDateTime.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        String formattedDateTime = currentDateTime.format(formatter);

                        deliveryData.setStatus("delivered");

                        // Set the delivery data in the delivered node
                        ordersRef.child("delivered").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                if (!dataSnapshot.exists()) {
                                    // Create the node if it doesn't exist
                                    ordersRef.child("delivered").child(orderId).setValue(deliveryData)
                                            .addOnCompleteListener(task -> {
                                                if (task.isSuccessful()) {
                                                    // Update only specific fields (dateFinished) under the delivered order
                                                    ordersRef.child("delivered").child(orderId).child("dateFinished").setValue(formattedDateTime)
                                                            .addOnCompleteListener(task1 -> {
                                                                if (task1.isSuccessful()) {
                                                                    Log.d("Log", "dateFinished added successfully");
                                                                }
                                                            });
                                                }
                                            });
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {
                                Log.e("Error", "Error checking 'delivered' node: " + databaseError.getMessage());
                            }
                        });

                        // Remove the deliveryData from the active node
                        ordersRef.child("active").child(orderId).removeValue();

                        // Update customer’s deliveredOrders
                        assert customerId != null;
                        customersRef.child(customerId).child("deliveredOrders").child(orderId).setValue(true);
                        customersRef.child(customerId).child("activeOrders").child(orderId).removeValue();

                        // Update driver’s deliveredDeliveries
                        driversRef.child(driverId).child("deliveredDeliveries").child(orderId).setValue(true);
                        driversRef.child(driverId).child("performanceInfo/totalDeliveries").addListenerForSingleValueEvent(new ValueEventListener(){

                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                int totalDeliveries = 0; // def value
                                if (snapshot.exists() && snapshot.getValue() != null) {
                                    totalDeliveries = Integer.parseInt(snapshot.getValue().toString());
                                }
                                totalDeliveries++;
                                Log.d("totalDeliveries", String.valueOf(totalDeliveries));
                                driversRef.child(driverId).child("performanceInfo/totalDeliveries").setValue(String.valueOf(totalDeliveries));
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {

                            }
                        });
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors
            }
        });

        // Update UI or navigate to another activity if needed
        Toast.makeText(DeliveryDetailsActivity.this, "Delivery Accepted", Toast.LENGTH_SHORT).show();
        finish(); // Or navigate to another screen
    }

    public void cancelDeliveryRequest() {

        String orderId = intent.getStringExtra("orderId");
        String customerId = intent.getStringExtra("customerId");
        String driverId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();

        // Create references to the necessary paths in the database
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("Orders");
        DatabaseReference customersRef = FirebaseDatabase.getInstance().getReference("Customers");
        DatabaseReference driversRef = FirebaseDatabase.getInstance().getReference("Drivers");

        assert orderId != null;
        ordersRef.child("active").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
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
                        ordersRef.child("active").child(orderId).removeValue();

                        // Update customer Source Node
                        assert customerId != null;
                        customersRef.child(customerId).child("activeOrders").child(orderId).removeValue();
                        customersRef.child(customerId).child("canceledOrders").child(orderId).setValue(true);

                        // Update driver Source Node
                        driversRef.child(driverId).child("activeDeliveries").child(orderId).removeValue();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors
            }
        });

        // Update UI or navigate to another activity if needed
        Toast.makeText(DeliveryDetailsActivity.this, "Delivery Canceled", Toast.LENGTH_SHORT).show();
        finish(); // Or navigate to another screen
    }
}

//old code:
//
//        if (isDeliveryFinished) {
////            finishDeliveryBtn.setVisibility(View.GONE);
////        } else {
////            finishDeliveryBtn.setVisibility(View.VISIBLE);
////            finishDeliveryBtn.setOnClickListener(v -> {
////                // Mark the delivery as finished and go back to the list
////                finishDelivery();
////            });
////        }


//    private void finishDelivery() {
//        // Return the position of the delivery to be moved
//        Intent resultIntent = new Intent();
//        resultIntent.putExtra("position", getIntent().getIntExtra("position", -1));
//        setResult(RESULT_OK, resultIntent);
//        finish(); // Close the activity
//    }
