package com.example.driver;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.OkHttpClient;

public class CustomerProfileFragment extends Fragment {

    FirebaseUser customerUser;

    ImageButton editProfileBtn, settingsBtn, uploadPfpBtn;
    ImageView customerPfpIV;
    ProgressBar uploadPfpPB;
    String uploadedCustomerPfpUrl;
    TextView customerProfileFirstNameTV, customerProfileLastNameTV, customerProfileEmailTV, customerProfilePhoneNumTV, customerProfileIbanTV;
    EditText customerProfileFirstNameET, customerProfileLastNameET, customerProfileEmailET, customerProfilePhoneNumET, customerProfileIbanET;
    boolean isCustomerProfileFirstNameValid, isCustomerProfileLastNameValid, isCustomerProfilePhoneNumValid;
    Button saveProfileEdit, cancelProfileEdit;
    LinearLayout saveOrCancelBtn;
    RecyclerView deliveredOrdersRV;
    TextView textNoDeliveredOrders;
    CustomerOrdersAdapter deliveredOrdersAdapter;
    List<DeliveryData> deliveredOrders;
    DatabaseReference ordersDatabaseRef;
    DatabaseReference customersDatabaseRef;
    FirebaseAuth auth;
    String customerId;
    ActivityResultLauncher<Intent> filePickerLauncher;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_customer_profile, container, false);

        customerUser = FirebaseAuth.getInstance().getCurrentUser();

        editProfileBtn = view.findViewById(R.id.customer_edit_profile_btn);
        settingsBtn = view.findViewById(R.id.customer_settings_btn);
        uploadPfpBtn = view.findViewById(R.id.customer_edit_pfp_btn);
        customerPfpIV = view.findViewById(R.id.customer_profile_picture);
        uploadPfpPB = view.findViewById(R.id.pb_upload_profile_picture);

        customerProfileFirstNameTV = view.findViewById(R.id.tv_customer_profile_first_name);
        customerProfileLastNameTV = view.findViewById(R.id.tv_customer_profile_last_name);
        customerProfileEmailTV = view.findViewById(R.id.tv_customer_profile_email);
        customerProfilePhoneNumTV = view.findViewById(R.id.tv_customer_profile_phone_number);
        customerProfileIbanTV = view.findViewById(R.id.tv_customer_profile_iban);
        customerProfileFirstNameET = view.findViewById(R.id.et_customer_profile_first_name);
        customerProfileLastNameET = view.findViewById(R.id.et_customer_profile_last_name);
        //customerProfileEmailET = view.findViewById(R.id.et_customer_profile_email);
        customerProfilePhoneNumET = view.findViewById(R.id.et_customer_profile_phone_number);
        customerProfileIbanET = view.findViewById(R.id.et_customer_profile_iban);
        saveOrCancelBtn = view.findViewById(R.id.linear_layout_save_or_cancel_customer_profile_edit);
        saveProfileEdit = view.findViewById(R.id.btn_save_customer_profile_edit);
        cancelProfileEdit = view.findViewById(R.id.btn_cancel_customer_profile_edit);
        deliveredOrdersRV = view.findViewById(R.id.rv_delivered_orders);
        textNoDeliveredOrders = view.findViewById(R.id.tv_no_delivered_orders);

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            Uri fileUri = data.getData();
                            // Call uploadFile method with the fileUri and the type of file
                            uploadFile(fileUri, "inspection_report", uploadPfpPB, uploadPfpBtn, customerPfpIV);
                        }
                    }
                }
        );

        // Initialize delivered RecyclerView
        deliveredOrdersRV.setLayoutManager(new LinearLayoutManager(getContext()));
        deliveredOrders = new ArrayList<>();
        deliveredOrdersAdapter = new CustomerOrdersAdapter(requireContext(), deliveredOrders);
        deliveredOrdersRV.setAdapter(deliveredOrdersAdapter);

        // Initialize Firebase Database references
        ordersDatabaseRef = FirebaseDatabase.getInstance().getReference("Orders");
        customersDatabaseRef = FirebaseDatabase.getInstance().getReference("Customers");
        auth = FirebaseAuth.getInstance();
        customerId = Objects.requireNonNull(auth.getCurrentUser()).getUid();

        // Load customer’s pending and active orders
        loadCustomerOrders();

        customersDatabaseRef.child(customerId).child("personalInfo")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        customerProfileFirstNameTV.setText(snapshot.child("firstName").getValue(String.class));
                        customerProfileLastNameTV.setText(snapshot.child("lastName").getValue(String.class));
                        customerProfileEmailTV.setText(snapshot.child("email").getValue(String.class));
                        customerProfilePhoneNumTV.setText(snapshot.child("phoneNumber").getValue(String.class));
                        customerProfileIbanTV.setText(snapshot.child("iban").getValue(String.class));
                        uploadedCustomerPfpUrl = snapshot.child("profilePictureURLFile").getValue(String.class);
                        if (uploadedCustomerPfpUrl != null) {

                            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                                    .connectTimeout(10, TimeUnit.SECONDS)
                                    .readTimeout(10, TimeUnit.SECONDS)
                                    .writeTimeout(10, TimeUnit.SECONDS)
                                    .build();

                            Glide.get(requireContext()).getRegistry().replace(
                                    GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
                            );

                            Glide.with(requireContext())
                                    .load(uploadedCustomerPfpUrl)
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
                                    .into(customerPfpIV);

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle possible errors
                    }
                });

        editProfileBtn.setOnClickListener(view1 -> {
            customerProfileFirstNameET.setText(customerProfileFirstNameTV.getText());
            customerProfileLastNameET.setText(customerProfileLastNameTV.getText());
            //customerProfileEmailET.setText(customerProfileEmailTV.getText());
            customerProfilePhoneNumET.setText(customerProfilePhoneNumTV.getText());
            customerProfileIbanET.setText(customerProfileIbanTV.getText());

            customerProfileFirstNameET.setVisibility(View.VISIBLE);
            customerProfileLastNameET.setVisibility(View.VISIBLE);
            customerProfileFirstNameTV.setVisibility(View.GONE);
            customerProfileLastNameTV.setVisibility(View.GONE);

            //customerProfileEmailET.setVisibility(View.VISIBLE);
            //customerProfileEmailTV.setVisibility(View.GONE);

            customerProfilePhoneNumET.setVisibility(View.VISIBLE);
            customerProfilePhoneNumTV.setVisibility(View.GONE);

            customerProfileIbanET.setVisibility(View.VISIBLE);
            customerProfileIbanTV.setVisibility(View.GONE);

            saveOrCancelBtn.setVisibility(View.VISIBLE);
            editProfileBtn.setVisibility(View.GONE);
        });

        settingsBtn.setOnClickListener(view1 -> startActivity(new Intent(getActivity(), Settings.class)));

        uploadPfpBtn.setOnClickListener(view1 -> openFilePicker());

        customerPfpIV.setOnClickListener(view1 -> viewImageDialog(requireContext(), uploadedCustomerPfpUrl));

        String regexName = "^[a-zA-Zء-ي']{1,10} ?[a-zA-Zء-ي']{0,10}$";
        Pattern pattern = Pattern.compile(regexName);
        customerProfileFirstNameET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                String firstNameInputText = customerProfileFirstNameET.getText().toString();
                if (!firstNameInputText.isEmpty()) {
                    Matcher matcher = pattern.matcher(firstNameInputText);
                    if (matcher.matches()) {
                        isCustomerProfileFirstNameValid = true;
                    } else {
                        isCustomerProfileFirstNameValid = false;
                        customerProfileFirstNameET.setError("Invalid input");
                    }
                } else {
                    isCustomerProfileFirstNameValid = false;
                    customerProfileFirstNameET.setError("This field is required");
                }
            }
        });

        customerProfileLastNameET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                String firstNameInputText = customerProfileLastNameET.getText().toString();
                if (!firstNameInputText.isEmpty()) {
                    Matcher matcher = pattern.matcher(firstNameInputText);
                    if (matcher.matches()) {
                        isCustomerProfileLastNameValid = true;
                    } else {
                        isCustomerProfileLastNameValid = false;
                        customerProfileLastNameET.setError("Invalid input");
                    }
                } else {
                    isCustomerProfileLastNameValid = false;
                    customerProfileLastNameET.setError("This field is required");
                }
            }
        });

//        customerProfileEmailET.setOnFocusChangeListener((v, b) -> {
//            if (!b) {
//                // check if the EditText is empty
//                if (TextUtils.isEmpty(customerProfileEmailET.getText().toString())) {
//                    customerProfileEmailET.setError("This field is required");
//                } else {
//                    if (!InputValidationUtils.isEmailValid(customerProfileEmailET)) {
//                        customerProfileEmailET.setError("Email is invalid");
//                        customerProfileEmailET.setHint("example@gmail.com");
//                        //Toast.makeText(getContext(), "Input email as: taqmasha@driver.com", Toast.LENGTH_LONG).show();
//                    } else {
//                        //validate Email by sending verification code
//                    }
//                }
//            }
//        });

        customerProfilePhoneNumET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                // check if the EditText is empty
                if (TextUtils.isEmpty(customerProfilePhoneNumET.getText().toString())) {
                    isCustomerProfilePhoneNumValid = false;
                    customerProfilePhoneNumET.setError("This field is required");
                } else {
                    if (customerProfilePhoneNumET.getText().toString().length() != 10) {
                        isCustomerProfilePhoneNumValid = false;
                        customerProfilePhoneNumET.setError("Phone number must be 10 digits");
                    } else {
                        isCustomerProfilePhoneNumValid = true;
                    }
                }
            }
        });

        customerProfileIbanET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                // check if the EditText is empty
                if (TextUtils.isEmpty(customerProfileIbanET.getText().toString())) {
                    customerProfileIbanET.setError("This field is required");
                }
            }
        });

        saveProfileEdit.setOnClickListener(view1 -> {

            customerProfileFirstNameET.clearFocus();
            customerProfileLastNameET.clearFocus();
            //customerProfileEmailET.clearFocus();
            customerProfilePhoneNumET.clearFocus();
            customerProfileIbanET.clearFocus();

            // check if any field has an error
            if (!areFieldsValid()) {
                Toast.makeText(getContext(), "Please correct errors in the form before saving.", Toast.LENGTH_LONG).show();
                return; // do not proceed if there are errors
            }

            if (customerProfileFirstNameTV.getText().toString().equals(customerProfileFirstNameET.getText().toString())
                    && customerProfileLastNameTV.getText().toString().equals(customerProfileLastNameET.getText().toString())
                    //&& customerProfileEmailTV.getText().toString().equals(customerProfileEmailET.getText().toString())
                    && customerProfilePhoneNumTV.getText().toString().equals(customerProfilePhoneNumET.getText().toString())
                    && customerProfileIbanTV.getText().toString().equals(customerProfileIbanET.getText().toString())) {
                Toast.makeText(getContext(), "data did not get modified", Toast.LENGTH_LONG).show();
            } else {
                customerProfileFirstNameTV.setText(customerProfileFirstNameET.getText().toString());
                customerProfileLastNameTV.setText(customerProfileLastNameET.getText().toString());
                //customerProfileEmailTV.setText(customerProfileEmailET.getText().toString());
                customerProfilePhoneNumTV.setText(customerProfilePhoneNumET.getText().toString());
                customerProfileIbanTV.setText(customerProfileIbanET.getText().toString());

                customerProfileFirstNameET.setVisibility(View.GONE);
                customerProfileLastNameET.setVisibility(View.GONE);
                customerProfileFirstNameTV.setVisibility(View.VISIBLE);
                customerProfileLastNameTV.setVisibility(View.VISIBLE);

                //customerProfileEmailET.setVisibility(View.GONE);
                //customerProfileEmailTV.setVisibility(View.VISIBLE);

                customerProfilePhoneNumET.setVisibility(View.GONE);
                customerProfilePhoneNumTV.setVisibility(View.VISIBLE);

                customerProfileIbanET.setVisibility(View.GONE);
                customerProfileIbanTV.setVisibility(View.VISIBLE);

                saveOrCancelBtn.setVisibility(View.GONE);
                editProfileBtn.setVisibility(View.VISIBLE);

                updateDataToFireBase();

                Log.d("Edit Profile Result", Arrays.toString(getInputData()));
            }
        });

        cancelProfileEdit.setOnClickListener(view13 -> {

            customerProfileFirstNameET.clearFocus();
            customerProfileLastNameET.clearFocus();
            //customerProfileEmailET.clearFocus();
            customerProfilePhoneNumET.clearFocus();
            customerProfileIbanET.clearFocus();

            customerProfileFirstNameET.setError(null);
            customerProfileLastNameET.setError(null);
            customerProfileFirstNameET.setVisibility(View.GONE);
            customerProfileLastNameET.setVisibility(View.GONE);
            customerProfileFirstNameTV.setVisibility(View.VISIBLE);
            customerProfileLastNameTV.setVisibility(View.VISIBLE);

            //customerProfileEmailET.setError(null);
            //customerProfileEmailET.setVisibility(View.GONE);
            //customerProfileEmailTV.setVisibility(View.VISIBLE);

            customerProfilePhoneNumET.setError(null);
            customerProfilePhoneNumET.setVisibility(View.GONE);
            customerProfilePhoneNumTV.setVisibility(View.VISIBLE);

            customerProfileIbanET.setError(null);
            customerProfileIbanET.setVisibility(View.GONE);
            customerProfileIbanTV.setVisibility(View.VISIBLE);

            saveOrCancelBtn.setVisibility(View.GONE);
            editProfileBtn.setVisibility(View.VISIBLE);
        });

        return view;
    }

    private void loadCustomerOrders() {
        // Retrieve delivered order IDs for the current customer
        customersDatabaseRef.child(customerId).child("deliveredOrders")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        deliveredOrders.clear();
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

    private void viewImageDialog(Context context, String getUrl) {
        // Create a dialog
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_image_viewer);
        dialog.setCancelable(true);

        // Set the dialog size (optional)
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.copyFrom(Objects.requireNonNull(dialog.getWindow()).getAttributes());
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT; // Full width
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT; // Full height
        dialog.getWindow().setAttributes(layoutParams);

        // Load the national ID image URL from Firebase

        Log.d("imageViewDialog", "URL: " + getUrl);
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();

        Glide.get(dialog.getContext()).getRegistry().replace(
                GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
        );


        // Get the ImageView from the dialog layout
        ImageView imageView = dialog.findViewById(R.id.image_view_view_image_in_dialog);

        // Use Glide to load the image
        Glide.with(dialog.getContext())
                .load(getUrl)
                .placeholder(R.drawable.def_no_image)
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
                .into(imageView);

        // Show the dialog
        dialog.show();

    }

    private void openFilePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*"); // Allows all file types initially

        // if i want to upload a file without any restrictions, i finish the method with this:
        //filePickerLauncher.launch(intent);

        String[] mimeTypes;
//        if (isUploadingApplyingDriverNationalId) {
//            // Specify the MIME types you want to allow (PDF and images)
//            mimeTypes = new String[]{"application/pdf"};
//        } else {
        mimeTypes = new String[]{"image/jpeg", "image/png"};
//        }
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

        filePickerLauncher.launch(intent); // Launch the file picker using the ActivityResultLauncher
    }

    private void uploadFile(Uri fileUri, String fileType, ProgressBar progressBar, ImageButton uploadBtn, ImageView viewIV) {

        progressBar.setVisibility(View.VISIBLE);
        uploadBtn.setVisibility(View.GONE);

        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference storageRef = storage.getReference();

        // Get user details for naming the folder
        String userFolderName = customerProfileFirstNameTV.getText().toString() + customerProfileLastNameTV.getText().toString();

        // Create a unique file name inside the user's folder
        String uniqueFileName = fileType + "_" + System.currentTimeMillis() + "_" + fileUri.getLastPathSegment();
        StorageReference fileRef = storageRef.child("CustomersFiles/" + userFolderName + "/" + uniqueFileName);

        UploadTask uploadTask = fileRef.putFile(fileUri);
        uploadTask.addOnFailureListener(exception -> {
            Toast.makeText(getContext(), "Upload failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);
        }).addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl()
                .addOnSuccessListener(uri -> {
            uploadedCustomerPfpUrl = uri.toString();

            customersDatabaseRef.child(customerId).child("personalInfo/profilePictureURLFile").setValue(uploadedCustomerPfpUrl)
                    .addOnCompleteListener(task1 -> {
                        if (task1.isSuccessful()) {
                            Log.d("FireBase", "added profile picture successfully");
                        }
                    });

            Log.d("ProfilePictureURL", "URL: " + uploadedCustomerPfpUrl);
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .writeTimeout(10, TimeUnit.SECONDS)
                    .build();

            Glide.get(requireContext()).getRegistry().replace(
                    GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
            );

            Glide.with(requireContext())
                    .load(uploadedCustomerPfpUrl)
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
                    .into(viewIV);


            Toast.makeText(getContext(), "Upload successful", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);

        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Failed to retrieve download URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);
        }));
    }

    private void fetchOrderDetails(String orderId) {
        // Fetch order details by order ID from the orders node
        ordersDatabaseRef.child("delivered").child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot orderSnapshot) {
                DeliveryData orderData = orderSnapshot.getValue(DeliveryData.class);
                if (orderData != null) {
                    deliveredOrders.add(orderData);
                    deliveredOrdersAdapter.notifyDataSetChanged();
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
        if (deliveredOrders.isEmpty()) {
            textNoDeliveredOrders.setVisibility(View.VISIBLE);
        } else {
            textNoDeliveredOrders.setVisibility(View.GONE);
        }
    }

    private boolean areFieldsValid() {
        boolean isValid = true;

        // Check if each field has no errors
        if (customerProfileFirstNameET.getError() != null) isValid = false;
        if (customerProfileLastNameET.getError() != null) isValid = false;
        //if (customerProfileEmailET.getError() != null) isValid = false;
        if (customerProfilePhoneNumET.getError() != null) isValid = false;
        if (customerProfileIbanET.getError() != null) {
            if (!InputValidationUtils.isIbanValid(customerProfileIbanET)) isValid = false;
        }
        return isValid;
    }

    // getting data input to save in the database
    public String[] getInputData() {
        if (areFieldsValid()) {
            return new String[]{
                    customerProfileFirstNameET.getText().toString(),
                    customerProfileLastNameET.getText().toString(),
                    //customerProfileEmailET.getText().toString(),
                    customerProfilePhoneNumET.getText().toString(),
                    customerProfileIbanET.getText().toString(),
            };
        }
        return null;

    }

    public void updateDataToFireBase() {
        // Reference to Firebase Realtime Database
        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference();

        // Define the path to the specific customer and the personalInfo node
        DatabaseReference personalInfoRef = databaseRef.child("Customers").child(customerUser.getUid()).child("personalInfo");

        // Create a map to hold the updated values
        Map<String, Object> updates = new HashMap<>();
        updates.put("firstName", customerProfileFirstNameTV.getText().toString());
        updates.put("lastName", customerProfileLastNameTV.getText().toString());
        //updates.put("email", customerProfileEmailTV.getText().toString());
        updates.put("phoneNumber", customerProfilePhoneNumTV.getText().toString());
        updates.put("iban", customerProfileIbanTV.getText().toString());

        // Update the values in the database
        personalInfoRef.updateChildren(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Update was successful
                        Log.d("Update Customer", "Customer data updated successfully.");
                    } else {
                        // Update failed
                        Log.e("Update Customer", "Failed to update customer data.", task.getException());
                    }
                });
    }
}
