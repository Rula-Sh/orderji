package com.example.driver;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

// url location links
//from phone
//  https://maps.app.goo.gl/GJADKZM3xjuDC8G18?g_st=ac
//from browser
//  https://maps.app.goo.gl/B52Kdc2S7H2h5tTb6
//  https://maps.app.goo.gl/xq43cWn7mQTwzJVj9

public class CustomerCreateOrder extends AppCompatActivity {

    Spinner assignedDriverSP, orderContentsSP, orderWeightSP, orderDeliveryTypePS;
    String selectedDriver, selectedOrderWeight, selectedDeliveryType, deliveryTimeLimit;
    String[] orderContentsIconNames, deliveryTypeIconNames;
    ArrayList<ListItem> driversNamesList = new ArrayList<>();
    ArrayList<ListItem> orderContentsList = new ArrayList<>();
    ArrayList<ListItem> orderWeightList = new ArrayList<>();
    ArrayList<ListItem> orderDeliveryTypeList = new ArrayList<>();
    List<ListItem> orderContentsSelectedItems = new ArrayList<>();
    EditText orderFromLocationAET, orderToLocationA2ET, orderToLocationA3ET, orderToLocationA4ET, orderToLocationBET, customerIbanEt, customerOrderDescriptionET;
    TextInputLayout ibanLayout;
    Boolean isCustomerIbanValid;
    RadioGroup orderPaymentMethodRG;
    RadioButton orderPayCashRB, orderPayOnlineRB;
    Button sendOrderBtn;
    String directionsURL, fromCoordinates, toCoordinates;
    ImageButton addDeliveryLocation, openDirections;
    Thread t;

    DatabaseReference databaseRef;
    FirebaseAuth auth;
    String customerId;
    String customerIbanFromDB;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.customer_create_order);

        assignedDriverSP = findViewById(R.id.sp_customer_drivers_names);
        orderContentsSP = findViewById(R.id.sp_customer_order_contents);
        orderWeightSP = findViewById(R.id.sp_customer_order_weight);
        orderDeliveryTypePS = findViewById(R.id.sp_customer_delivery_type);
        orderFromLocationAET = findViewById(R.id.et_from_location_a);
        orderToLocationA2ET = findViewById(R.id.et_to_location_a2);
        orderToLocationA3ET = findViewById(R.id.et_to_location_a3);
        orderToLocationA4ET = findViewById(R.id.et_to_location_a4);
        orderToLocationBET = findViewById(R.id.et_to_location_b);
        addDeliveryLocation = findViewById(R.id.add_delivery_location);
        openDirections = findViewById(R.id.open_directions);
        orderPaymentMethodRG = findViewById(R.id.rg_customer_payment_method);
        orderPayCashRB = findViewById(R.id.rb_customer_payment_cash);
        orderPayOnlineRB = findViewById(R.id.rb_customer_payment_online);
        ibanLayout = findViewById(R.id.filledTextField_customer_iban_in_order);
        customerIbanEt = findViewById(R.id.et_customer_iban_in_order);
        customerOrderDescriptionET = findViewById(R.id.et_customer_order_description);
        sendOrderBtn = findViewById(R.id.btn_customer_send_order);

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Drivers");
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                driversNamesList.clear(); // Clear existing drivers to avoid duplication
                int id = 0;
                driversNamesList.add(new ListItem("Any", id++));

                for (DataSnapshot driverSnapshot : dataSnapshot.getChildren()) {
                    Driver driver = driverSnapshot.getValue(Driver.class);
                    if (driver != null) {
                        driversNamesList.add(new ListItem(driver.getPersonalInfo().getFullName(), id++));  // Add the driver to the list
                    }
                }
                Intent intent = getIntent();
                int driverPosition = intent.getIntExtra("driverPosition", -2) + 1;
                CustomSpinnerAdapter adapterDriver = new CustomSpinnerAdapter(CustomerCreateOrder.this, driversNamesList, null, "Any");
                assignedDriverSP.setAdapter(adapterDriver);
                assignedDriverSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {

                        if (driverPosition != -1) {
                            position = driverPosition;
                            assignedDriverSP.setSelection(position);
                        }
                        selectedDriver = assignedDriverSP.getSelectedItem().toString();
                        Log.d("TAG", "selected: " + selectedDriver);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });


        setItemsTextsForSpinner(orderContentsList, R.array.order_contents);
        orderContentsIconNames = getResources().getStringArray(R.array.order_contents_images_names);
        MultiSelectSpinnerAdapter adapterOrderContents = new MultiSelectSpinnerAdapter(this, orderContentsList, orderContentsSelectedItems, orderContentsIconNames, true, "Select Order Contents");
        orderContentsSP.setAdapter(adapterOrderContents);
        adapterOrderContents.setOnItemSelectedListener((selectedItems, pos) -> {

            Log.d("TAG", "selected: " + orderContentsSelectedItems); // log the selected item

            StringBuilder selectedOrderContents = new StringBuilder();
            if (selectedItems.isEmpty()) {
                orderContentsSP.setPrompt("Order Contents"); // if none was selected
            } else {
                for (ListItem item : selectedItems) {
                    selectedOrderContents.append(item.getName()).append(", "); // add item to selectedOrderContents when selected
                }
                // remove comma and space
                selectedOrderContents.delete(selectedOrderContents.length() - 2, selectedOrderContents.length());
                orderContentsSP.setPrompt(selectedOrderContents.toString());
            }
            Log.d("getSelectedItems", selectedItems.toString()); // log selected items
            Log.d("getSelectedItems size", String.valueOf(selectedItems.size()));// log the number of selected items
        });

        setItemsTextsForSpinner(orderWeightList, R.array.order_weight);
        CustomSpinnerAdapter adapterOrderWeight = new CustomSpinnerAdapter(this, orderWeightList, null, "Select Order Weight");
        orderWeightSP.setAdapter(adapterOrderWeight);
        orderWeightSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                if (position != 0) {
                    selectedOrderWeight = orderWeightSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + selectedOrderWeight);
                } else {
                    selectedOrderWeight = null;
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        setItemsTextsForSpinner(orderDeliveryTypeList, R.array.delivery_type);
        deliveryTypeIconNames = getResources().getStringArray(R.array.delivery_type_images_names);
        CustomSpinnerAdapter adapterDeliverySpeed = new CustomSpinnerAdapter(this, orderDeliveryTypeList, deliveryTypeIconNames, "Select Delivery Type");
        orderDeliveryTypePS.setAdapter(adapterDeliverySpeed);
        orderDeliveryTypePS.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    selectedDeliveryType = orderDeliveryTypePS.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + selectedDeliveryType);
                    switch (position) {
                        case 1:
                            deliveryTimeLimit = "1h";
                            break;
                        case 2:
                            deliveryTimeLimit = "5d";
                            break;
                        case 4:
                            deliveryTimeLimit = "2d";
                            break;
                        case 5:
                            deliveryTimeLimit = "24h";
                            break;
                        case 6:
                            deliveryTimeLimit = "48h";
                            break;
                        case 7:
                            deliveryTimeLimit = "12h";
                            break;
                        default:
                            deliveryTimeLimit = "20d";
                    }
                } else {
                    selectedDeliveryType = null;
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        orderFromLocationAET.setOnFocusChangeListener((v, b) -> locationsOnFocusChangedListener(orderFromLocationAET, b));
        orderFromLocationAET.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (orderFromLocationAET.getCompoundDrawables()[2] != null && // this checks of the help icon exists , 2 represents where the icon is
                        event.getRawX() >= (orderFromLocationAET.getRight() - orderFromLocationAET.getCompoundDrawables()[2].getBounds().width())) { // this check if the user clicked in the icon
                    if (orderFromLocationAET.getError() == null) {
                        // Show the dialog if there's no error // used to show the dialog for the first time?
                        InputValidationUtils.showStepsDialog(this, this);
                    }
                    // Clear the error to prevent the error icon from showing
                    orderFromLocationAET.setError(null);
                    return true;
                }
            }
            return false;
        });

        orderToLocationA2ET.setOnFocusChangeListener((v, b) -> locationsOnFocusChangedListener(orderToLocationA2ET, b));

        orderToLocationA3ET.setOnFocusChangeListener((v, b) -> locationsOnFocusChangedListener(orderToLocationA3ET, b));

        orderToLocationA3ET.setOnFocusChangeListener((v, b) -> locationsOnFocusChangedListener(orderToLocationA3ET, b));

        orderToLocationBET.setOnFocusChangeListener((v, b) -> locationsOnFocusChangedListener(orderToLocationBET, b));

        openDirections.setOnClickListener(v -> {
            getDirections(orderFromLocationAET.getText().toString(), orderToLocationBET.getText().toString());
            if (fromCoordinates != null && toCoordinates != null) {
                // Launch Google Maps with the extracted coordinates
                launchGoogleMaps();
            } else {
                Log.e("Error", "Could not extract coordinates from one or both URLs");
            }
        });
        orderPayCashRB.setOnCheckedChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                ibanLayout.setVisibility(View.GONE);
            }
        });

        orderPayOnlineRB.setOnCheckedChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                auth = FirebaseAuth.getInstance();
                databaseRef = FirebaseDatabase.getInstance().getReference();
                customerId = Objects.requireNonNull(auth.getCurrentUser()).getUid();
                DatabaseReference customersRef = databaseRef.child("Customers").child(customerId);
                customersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            customerIbanFromDB = snapshot.child("personalInfo/iban").getValue(String.class);
                            if (customerIbanFromDB == null) {
                                ibanLayout.setVisibility(View.VISIBLE);
                            } else {
                                customerIbanEt.setText(customerIbanFromDB);
                                ibanLayout.setVisibility(View.VISIBLE);
                            }
                        } else {
                            Log.d("FirebaseValue", "Driver data not found!");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("FirebaseError", error.getMessage());
                    }
                });
            }
        });

        customerIbanEt.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                if (customerIbanEt.getText().toString().isEmpty()) {
                    customerIbanEt.setError("This field is required");
                    isCustomerIbanValid = false;
                } else if (InputValidationUtils.isIbanValid(customerIbanEt)) {
                    isCustomerIbanValid = true;
                    customerIbanEt.setError(null);
                }
            }
        });

        customerOrderDescriptionET.setOnFocusChangeListener((view, b) -> {
            if (!b) {
                if (customerOrderDescriptionET.getText().toString().isEmpty()) {
                    customerOrderDescriptionET.setError("field empty");
                }
            }
        });

        databaseRef = FirebaseDatabase.getInstance().getReference();
        auth = FirebaseAuth.getInstance();
        sendOrderBtn.setOnClickListener(view ->
        {
            if (validateInputs()) {
                HashMap<String, String> orderData = getInputData();

                sendOrderToFirebase(orderData);
            }
        });
    }

    private void setItemsTextsForSpinner(ArrayList<ListItem> list, int array) {

        list.clear();
        String[] listItems = getResources().getStringArray(array);

        for (int index = 0; index < listItems.length; index++) {
            list.add(new ListItem(listItems[index], index));
        }
    }

    private void locationsOnFocusChangedListener(EditText et, boolean b) {
        if (!b) {
            String url = et.getText().toString();
            if (url.isEmpty()) {
                et.setError("This field is required");
            } else {
                if (!InputValidationUtils.isValidGoogleMapsUrl(url)) {
                    et.setError("Invalid URL. Please enter a valid Google Maps link.");
                }
            }
        }

    }

    private void getDirections(String from, String to) {

        //from phone app
        //https://maps.app.goo.gl/GJADKZM3xjuDC8G18?g_st=ac
        //from browser
        //https://maps.app.goo.gl/B52Kdc2S7H2h5tTb6
        //https://maps.app.goo.gl/xq43cWn7mQTwzJVj9

        if (orderFromLocationAET.getError() != null || orderToLocationBET.getError() != null || orderFromLocationAET.getText().toString().isEmpty() || orderToLocationBET.getText().toString().isEmpty()) {
            Toast.makeText(this, "make sure the provided locations links are valid", Toast.LENGTH_SHORT).show();
            return;
        }

        t = new Thread(() -> {
            try {
                // Resolve the shortened URLs
                String resolvedFrom = resolveShortenedLink(from);
                String resolvedTo = resolveShortenedLink(to);

                // Extract coordinates
                fromCoordinates = extractCoordinates(resolvedFrom);
                toCoordinates = extractCoordinates(resolvedTo);

                Log.d("Resolved From URL", resolvedFrom);
                Log.d("Resolved To URL", resolvedTo);
                Log.d("From Coordinates", fromCoordinates);
                Log.d("To Coordinates", toCoordinates);

                directionsURL = "https://www.google.com/maps/dir/?api=1"
                        + "&origin=" + fromCoordinates
                        + "&destination=" + toCoordinates
                        + "&travelmode=driving"; // Can change 'driving' to 'walking', 'transit', etc.


            } catch (IOException e) {
                Log.e("Error", "Failed to resolve links", e);
            }
        });
        t.start();

    }

    // Resolves a shortened Google Maps URL to its original URL
    public String resolveShortenedLink(String shortUrl) throws IOException {
        String finalUrl = shortUrl;
        HttpURLConnection connection;
        while (true) {
            URL url = new URL(finalUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setInstanceFollowRedirects(false); // Manually handle redirects
            connection.connect();
            String redirectedUrl = connection.getHeaderField("Location");

            if (redirectedUrl == null) {
                // No more redirects; we've reached the final URL
                break;
            }

            finalUrl = redirectedUrl;
            connection.disconnect();
        }
        return finalUrl;
        /*        public String resolveShortenedLink(String shortUrl) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(shortUrl).openConnection();
        connection.setInstanceFollowRedirects(false); // Don't follow redirects automatically
        String redirectedUrl = connection.getHeaderField("Location"); // Get the redirected URL
        connection.disconnect();
        return redirectedUrl;
    }*/
    }

    // Extracts coordinates from a resolved Google Maps URL
    public String extractCoordinates(String url) {
        try {
            Log.d("ExtractCoordinates", "Processing URL: " + url);
            if (url.contains("@")) {
                int atIndex = url.indexOf("@");
                int commaIndex = url.indexOf(",", atIndex);
                int end = url.indexOf(",", commaIndex + 1);
                if (end == -1) end = url.length();
                return url.substring(atIndex + 1, end);
            }

            if (url.contains("/maps/search/")) {
                String prefix = "/maps/search/";
                int start = url.indexOf(prefix) + prefix.length();// Start after '/maps/search/'
                int end = url.indexOf("?", start); // End before '?'
                if (end == -1) end = url.length();// Handle URLs without query parameters
                return url.substring(start, end); // Returns coordinates as "lat,lng"
            }

            if (url.contains("!3d") && url.contains("!4d")) {
                int latIndex = url.indexOf("!3d") + 3; // Start of latitude
                int lonIndex = url.indexOf("!4d") + 3; // Start of longitude

                int latEnd = url.indexOf("!", latIndex);
                if (latEnd == -1) latEnd = url.length();

                int lonEnd = url.indexOf("!", lonIndex);
                if (lonEnd == -1) lonEnd = url.indexOf("?", lonIndex); // Stop at '?' if present
                if (lonEnd == -1) lonEnd = url.length(); // If no '?', take till end of URL

                String latitude = url.substring(latIndex, latEnd);
                String longitude = url.substring(lonIndex, lonEnd);

                return latitude + "," + longitude;
            }

        } catch (Exception e) {
            Log.e("ExtractCoordinates", "Failed to extract coordinates", e);
        }
        return null;// Coordinates not found
    }

    // Launches Google Maps with directions between two sets of coordinates
    public void launchGoogleMaps() {

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(directionsURL));
        intent.setPackage("com.google.android.apps.maps"); // Ensure it opens in Google Maps

        // Check if Google Maps is installed
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Log.e("Error", "Google Maps app is not installed");
        }
    }

    private HashMap<String, String> getInputData() {
        Log.i("TAG", "getting data");

        StringBuilder selectedOrderContents = new StringBuilder();
        for (ListItem item : orderContentsSelectedItems) {
            selectedOrderContents.append(item.getName()).append(", ");
        }
        // remove the last comma and space
        selectedOrderContents.delete(selectedOrderContents.length() - 2, selectedOrderContents.length());

        HashMap<String, String> data = new HashMap<>();
        data.put("assignedDriver", selectedDriver);
        data.put("orderContents", selectedOrderContents.toString());
        data.put("orderWeight", selectedOrderWeight);
        data.put("deliveryType", selectedDeliveryType);
        data.put("deliveryTimeLimit", deliveryTimeLimit);
        data.put("fromLocationA", orderFromLocationAET.getText().toString());
        if (orderToLocationA4ET.getVisibility() == View.VISIBLE) {
            data.put("toLocation2A", orderToLocationA2ET.getText().toString());
            data.put("toLocation3A", orderToLocationA3ET.getText().toString());
            data.put("toLocation4A", orderToLocationA4ET.getText().toString());
        } else if (orderToLocationA3ET.getVisibility() == View.VISIBLE) {
            data.put("toLocation2A", orderToLocationA2ET.getText().toString());
            data.put("toLocation3A", orderToLocationA3ET.getText().toString());
        } else if (orderToLocationA2ET.getVisibility() == View.VISIBLE) {
            data.put("toLocation2A", orderToLocationA2ET.getText().toString());
        }
        data.put("toLocationB", orderToLocationBET.getText().toString());
        if (orderPayCashRB.isChecked()) {
            data.put("paymentMethod", orderPayCashRB.getText().toString());
        } else if (orderPayOnlineRB.isChecked()) {
            data.put("paymentMethod", orderPayOnlineRB.getText().toString());
            // save iban if it was added for the first time customer personal data
        }
        data.put("deliveryDescription", customerOrderDescriptionET.getText().toString());
        return data;
    }

    public boolean validateInputs() {
        // Basic validation for required fields
        boolean isBasicValid = !orderContentsSelectedItems.isEmpty() &&
                selectedOrderWeight != null &&
                selectedDeliveryType != null &&
                orderFromLocationAET.getError() == null &&
                orderToLocationBET.getError() == null &&
                customerOrderDescriptionET.getError() == null;

        if (!isBasicValid) {
            if (orderContentsSelectedItems.isEmpty()) {
                Toast.makeText(this, "Please select your order contents", Toast.LENGTH_SHORT).show();
            } else if (selectedOrderWeight == null) {
                Toast.makeText(this, "Please select your order weight", Toast.LENGTH_SHORT).show();
            } else if (selectedDeliveryType == null) {
                Toast.makeText(this, "Please select your delivery type", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please complete the order before submitting", Toast.LENGTH_SHORT).show();
            }

            return false;
        }

        // Check payment method selection
        if (orderPaymentMethodRG.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Additional validation based on visible fields
        if (orderToLocationA4ET.getVisibility() == View.VISIBLE) {
            return orderToLocationA2ET.getError() == null &&
                    orderToLocationA3ET.getError() == null &&
                    orderToLocationA4ET.getError() == null;
        } else if (orderToLocationA3ET.getVisibility() == View.VISIBLE) {
            return orderToLocationA2ET.getError() == null &&
                    orderToLocationA3ET.getError() == null;
        } else if (orderToLocationA2ET.getVisibility() == View.VISIBLE) {
            return orderToLocationA2ET.getError() == null;
        } else if (customerIbanEt.getVisibility() == View.VISIBLE) {
            return InputValidationUtils.isIbanValid(customerIbanEt);
        }

        return true;
    }

    private void sendOrderToFirebase(HashMap<String, String> orderData) {
        // Generate a unique order ID
        String orderId = databaseRef.child("Orders").push().getKey();
        String customerId = Objects.requireNonNull(auth.getCurrentUser()).getUid();

        // Fetch the customer's full name and phone number
        databaseRef.child("Customers").child(customerId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String fullName = snapshot.child("personalInfo/firstName").getValue(String.class) + " " + snapshot.child("personalInfo/lastName").getValue(String.class);
                    String phoneNumber = snapshot.child("personalInfo/phoneNumber").getValue(String.class);

                    if (orderPayOnlineRB.isChecked()) {
                        if (customerIbanFromDB == null || !customerIbanFromDB.equals(customerIbanEt.getText().toString())) {
                            databaseRef.child("Customers").child(customerId).child("personalInfo/iban").setValue(customerIbanEt.getText().toString())
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            Log.d("Update IBAN:", "IBAN updated in the customer personal information");
                                        } else {
                                            Log.d("Update IBAN:", "Failed update new IBAN");
                                        }
                                    });
                        }
                    }

                    LocalDateTime currentDateTime = LocalDateTime.now();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    String formattedDateTime = currentDateTime.format(formatter);

                    // Add customer details to the order data
                    orderData.put("status", "pending");
                    orderData.put("customerId", customerId);
                    orderData.put("orderId", orderId);
                    orderData.put("customerFullName", fullName);
                    orderData.put("customerPhoneNumber", phoneNumber);
                    orderData.put("dateCreated", formattedDateTime);
                    getDirections(orderFromLocationAET.getText().toString(), orderToLocationBET.getText().toString());
                    try {
                        t.join();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    orderData.put("directionsURL", directionsURL);
                    orderData.put("fromCoordinates", fromCoordinates);
                    orderData.put("toCoordinates", toCoordinates);

                    // between the old v and the new v when i had the notifications problem... i added those: orderData.put("dateAccepted", ""); orderData.put("dateFinished", ""); orderData.put("driverId", "");

                    // Push the order data to the "orders" node in Firebase
                    assert orderId != null;
                    databaseRef.child("Orders").child("pending").child(orderId).setValue(orderData)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    // Add the order reference to the customer's "pendingOrders" node
                                    databaseRef.child("Customers").child(customerId).child("pendingOrders").child(orderId).setValue(true)
                                            .addOnCompleteListener(customerTask -> {
                                                if (customerTask.isSuccessful()) {
                                                    Toast.makeText(getApplicationContext(), "Order submitted successfully", Toast.LENGTH_SHORT).show();
                                                    finish();
                                                } else {
                                                    Toast.makeText(getApplicationContext(), "Failed to add order to customer data", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                } else {
                                    Toast.makeText(getApplicationContext(), "Failed to submit order", Toast.LENGTH_SHORT).show();
                                }
                            });
                } else {
                    Toast.makeText(getApplicationContext(), "Customer data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getApplicationContext(), "Error retrieving customer data", Toast.LENGTH_SHORT).show();
            }
        });
    }


}
