package com.example.driver;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;

public class ApplyingDriverSignUpFragment2 extends Fragment {

    Spinner applyingDriverYearsOfExperienceSP, applyingDriverVehiclesDrivenSP;
    ArrayList<ListItem> vehicleTypesList = new ArrayList<>();
    String[] vehicleTypes, vehicleTypeImageNames;
    List<ListItem> selectedItem = new ArrayList<>();
    String selectedYearsOfExperience;
    Button uploadApplyingDriverDriversLicenseBtn;
    Button viewApplyingDriverDriversLicenseBtn;
    String uploadedApplyingDriverDriversLicenseURL ="";
    ProgressBar uploadApplyingDriverDriversLicensePB;
    private ActivityResultLauncher<Intent> filePickerLauncher;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view2 = inflater.inflate(R.layout.applying_driver_sign_up_viewpager_item2, container, false);
        Log.v("TAG", "ApplyingDriverSignUpFragment2 - fragment 2");

        applyingDriverYearsOfExperienceSP = view2.findViewById(R.id.sp_applying_driver_years_of_experience);
        applyingDriverVehiclesDrivenSP = view2.findViewById(R.id.sp_applying_driver_vehicles_driven);
        uploadApplyingDriverDriversLicenseBtn = view2.findViewById(R.id.btn_upload_applying_driver_license);
        viewApplyingDriverDriversLicenseBtn = view2.findViewById(R.id.btn_view_applying_driver_license);
        uploadApplyingDriverDriversLicensePB = view2.findViewById(R.id.progress_bar_upload_applying_driver_license);

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            Uri fileUri = data.getData();
                            uploadFile(fileUri, uploadApplyingDriverDriversLicensePB, uploadApplyingDriverDriversLicenseBtn, viewApplyingDriverDriversLicenseBtn);

                        }
                    }
                }
        );

        applyingDriverYearsOfExperienceSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    selectedYearsOfExperience = parent.getItemAtPosition(position).toString();
                    Log.d("TAG", "selected: " + selectedYearsOfExperience);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedYearsOfExperience = null;
            }
        });

        // initialize items elements
        vehicleTypes = getResources().getStringArray(R.array.vehicle_types_list); // instead of: String[] vehicleTypes = {"Bicycle", "Motorcycle", "Electric Vehicle", "Hybrid Vehicle", "Taxi", "Sedan", "Hatchback", "SUV (Sport Utility Vehicle)", "Pickup Truck", "Van", "Minivan", "Bus", "Delivery Truck"};
        vehicleTypeImageNames = getResources().getStringArray(R.array.vehicle_type_image_names); // instead of: String[] vehicleTypeImageNames = {"bicycle_icon", "motorcycle_icon", "electric_car_icon", "hybrid_car_icon", "taxi_icon", "sedan_icon", "hatchback_icon", "suv_icon", "pickup_truck_icon", "van_icon", "mini_van_icon", "bus_icon", "delivery_truck_icon",};

        // insert items in vehicle types list
        for (int index = 0; index < vehicleTypes.length; index++) {
            vehicleTypesList.add(new ListItem(vehicleTypes[index], index));
        }
        // instead of:
//        String[] vehicleTypesArray = getResources().getStringArray(R.array.vehicle_types);
//        int index=0;
//        for (String vehicle : vehicleTypesArray) {
//            vehicleTypesList.add(new ListItem(vehicle, index));
//            index++;
//        }

        // create an adapter and use it when an item is selected
        MultiSelectSpinnerAdapter adapter = new MultiSelectSpinnerAdapter(requireContext(), vehicleTypesList, selectedItem, vehicleTypeImageNames, true, "Types of vehicles driven");
        applyingDriverVehiclesDrivenSP.setAdapter(adapter);

        adapter.setOnItemSelectedListener((selectedItems, pos) -> {
            Log.d("TAG", "selected: " + selectedItem);

            StringBuilder selectedNames = new StringBuilder();
            if (selectedItems.isEmpty()) {
                applyingDriverVehiclesDrivenSP.setPrompt("Types of vehicles driven");
            } else {
                for (ListItem item : selectedItems) {
                    selectedNames.append(item.getName()).append(", "); // add item to selectedNames when selected
                }
                // remove comma and space at the end
                selectedNames.delete(selectedNames.length() - 2, selectedNames.length());
                applyingDriverVehiclesDrivenSP.setPrompt(selectedNames.toString()); // set the spinner title to the selectedNames
            }

            Log.d("getSelectedItems", selectedItems.toString());
            Log.d("getSelectedItems size", String.valueOf(selectedItems.size()));
        });


        uploadApplyingDriverDriversLicenseBtn.setOnClickListener(v -> openFilePicker());
        viewApplyingDriverDriversLicenseBtn.setOnClickListener(view -> viewImageDialog(requireContext(),uploadedApplyingDriverDriversLicenseURL));

        return view2;
    }

    private void openFilePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*"); // Allows all file types initially

        String[] mimeTypes = new String[]{"image/jpeg", "image/png"};
        //String[] mimeTypes = new String[]{"application/pdf"};

        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

        filePickerLauncher.launch(intent);
    }

    private String getFullName() {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("UserFullName", Context.MODE_PRIVATE);
        return sharedPreferences.getString("fullName", "not_found"); // Default to not_found string if not found
    }

    private void uploadFile(Uri fileUri, ProgressBar progressBar,Button uploadBtn,Button viewBtn) {

        progressBar.setVisibility(View.VISIBLE);
        uploadBtn.setVisibility(View.GONE);

        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference storageRef = storage.getReference();

        // Get user details for naming the folder
        String userFolderName = getFullName();

        // Create a unique file name inside the user's folder
        String uniqueFileName = "Driver_License" + "_" + System.currentTimeMillis() + "_" + fileUri.getLastPathSegment();
        StorageReference fileRef = storageRef.child("jobApplicationsFiles/" + userFolderName + "/" + uniqueFileName);

        // Proceed with the file upload as before
        UploadTask uploadTask = fileRef.putFile(fileUri);
        uploadTask.addOnFailureListener(exception -> {
            Toast.makeText(getContext(), "Upload failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);
        }).addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {

            uploadedApplyingDriverDriversLicenseURL =uri.toString();
            Toast.makeText(getContext(), "Upload successful", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            viewBtn.setVisibility(View.VISIBLE);
        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Failed to retrieve download URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);
        }));
    }

    private void viewImageDialog(Context context, String getUrl) {
        // Create a dialog
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_image_viewer);
        dialog.setCancelable(true);

        // Set the dialog size
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.copyFrom(Objects.requireNonNull(dialog.getWindow()).getAttributes());
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT; // Full width
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT; // Full height
        dialog.getWindow().setAttributes(layoutParams);

        // Load the image URL from Firebase
        Log.d("imageViewDialog", "URL: " + getUrl);
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();

        Glide.get(dialog.getContext()).getRegistry().replace(
                GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
        );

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

    // check if all items were selected
    public boolean validateInputs() {
        Log.i("TAG", "validating selections");
        if (selectedYearsOfExperience != null && !selectedItem.isEmpty() && !uploadedApplyingDriverDriversLicenseURL.isEmpty()) {
            return true;
        } else if (selectedYearsOfExperience == null) {
            Toast.makeText(getContext(), "Please select years of experience.", Toast.LENGTH_SHORT).show();
        } else if(selectedItem.isEmpty()){
            Toast.makeText(getContext(), "Please select driven vehicle types", Toast.LENGTH_SHORT).show();
        } else if(uploadedApplyingDriverDriversLicenseURL.isEmpty()){
            Toast.makeText(getContext(),"Upload a your driver license first",Toast.LENGTH_SHORT).show();
        }
        return false;
//        return true;
    }

    // getting data input to save in the database
    public HashMap<String, String> getInputData() {
        Log.i("TAG", "getting data");
        if (selectedYearsOfExperience == null || selectedItem.isEmpty()) {
            return null;
        }

        StringBuilder selectedVehiclesDriven = new StringBuilder();
        for (ListItem item : selectedItem) {
            selectedVehiclesDriven.append(item.getName()).append(", ");
        }
        // remove the last comma and space
        selectedVehiclesDriven.delete(selectedVehiclesDriven.length() - 2, selectedVehiclesDriven.length());

        // Create a HashMap to hold the values
        HashMap<String, String> data = new HashMap<>();
        data.put("yearsOfExperience", selectedYearsOfExperience);
        data.put("vehiclesDriven", selectedVehiclesDriven.toString());
        data.put("driverLicenseURLFile", uploadedApplyingDriverDriversLicenseURL);

        return data;
    }

}