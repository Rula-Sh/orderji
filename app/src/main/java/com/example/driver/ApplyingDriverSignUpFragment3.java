package com.example.driver;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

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
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;

/**
 * multiline comments with the beginning of #####1 are for monitoring data transition between
 * Spinners and TextViews code when the user clicks on other.... the difference is without them the
 * edit texts are empty, with them the edit texts has the value of the selected item in the spinner
 */

public class ApplyingDriverSignUpFragment3 extends Fragment {

    // layout elements
    EditText applyingDriverVehicleRegistrationNumberET, applyingDriverVehicleTypeET, applyingDriverVehicleMakeET, applyingDriverVehicleModelET, applyingDriverVehicleYearET;
    Spinner applyingDriverVehicleTypeSP, applyingDriverVehicleMakeSP, applyingDriverVehicleModelSP, applyingDriverVehicleYearSP;
    Button uploadApplyingDriverVehicleLicenseBtn, uploadApplyingDriverVehicleInsuranceBtn, undoBtn, uploadApplyingDriverInspectionReportBtn;
    Button viewApplyingDriverVehicleLicenseBtn, viewApplyingDriverVehicleInsuranceBtn, viewApplyingDriverInspectionReportBtn;
    String uploadedApplyingDriverVehicleLicenseURL = "", uploadedApplyingDriverVehicleInsuranceURL = "", uploadedApplyingDriverInspectionReportURL = "";
    View spinnersLayout, editTextLayout;
    ProgressBar uploadApplyingDriverVehicleLicensePB, uploadApplyingDriverVehicleInsurancePB, uploadApplyingDriverInspectionReportPB;

    // variables
    // 1- vehicle types
    ArrayList<ListItem> vehicleTypesList = new ArrayList<>();
    String[] vehicleTypeIIconNames;
    String selectedVehicleType;
    // 2- vehicle maker
    ArrayList<ListItem> vehicleMakerList = new ArrayList<>();
    String[] vehicleMakerLogos;
    String selectedVehicleMaker;
    // 3- vehicle model
    ArrayList<ListItem> vehicleModelList = new ArrayList<>();
    String[] vehicleModels;
    String selectedVehicleModel;
    CustomSpinnerAdapter adapterVehicleModel;
    Map<String, Integer> vehicleModelMap;
    // 4- vehicle year
    ArrayList<ListItem> vehicleYearList = new ArrayList<>();
    String selectedVehicleYear;
    // #####1
    // monitor data transition between Spinners and TextViews
    boolean selected2;
    /**
     * I left those uncommented because i use them also when the user clicks on other, the default items does not show
     */
    String lastSelected1;
    String lastSelected2;
    String lastSelected3;
    String lastSelected4;


    private ActivityResultLauncher<Intent> filePickerLauncher;
    int buttonId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view3 = inflater.inflate(R.layout.applying_driver_sign_up_viewpager_item3, container, false);
        Log.v("TAG", "ApplyingDriverSignUpFragment3 - fragment 3");

        applyingDriverVehicleRegistrationNumberET = view3.findViewById(R.id.et_applying_driver_vehicle_registration_number);
        uploadApplyingDriverVehicleLicenseBtn = view3.findViewById(R.id.btn_upload_applying_driver_vehicle_license);
        viewApplyingDriverVehicleLicenseBtn = view3.findViewById(R.id.btn_view_applying_driver_vehicle_license);
        uploadApplyingDriverVehicleInsuranceBtn = view3.findViewById(R.id.btn_upload_applying_driver_vehicle_insurance);
        viewApplyingDriverVehicleInsuranceBtn = view3.findViewById(R.id.btn_view_applying_driver_vehicle_insurance);
        applyingDriverVehicleTypeSP = view3.findViewById(R.id.sp_applying_driver_vehicle_type);
        applyingDriverVehicleMakeSP = view3.findViewById(R.id.sp_applying_driver_vehicle_make);
        applyingDriverVehicleModelSP = view3.findViewById(R.id.sp_applying_driver_vehicle_model);
        applyingDriverVehicleYearSP = view3.findViewById(R.id.sp_applying_driver_vehicle_year);
        uploadApplyingDriverInspectionReportBtn = view3.findViewById(R.id.btn_upload_applying_driver_inspection_report);
        viewApplyingDriverInspectionReportBtn = view3.findViewById(R.id.btn_view_applying_driver_inspection_report);
        editTextLayout = view3.findViewById(R.id.ets_applying_driver_layout);
        spinnersLayout = view3.findViewById(R.id.sps_applying_driver_layout);
        undoBtn = view3.findViewById(R.id.btn_undo);

        uploadApplyingDriverVehicleLicensePB = view3.findViewById(R.id.progress_bar_upload_applying_driver_vehicle_license);
        uploadApplyingDriverVehicleInsurancePB = view3.findViewById(R.id.progress_bar_upload_applying_driver_vehicle_insurance);
        uploadApplyingDriverInspectionReportPB = view3.findViewById(R.id.progress_bar_upload_applying_driver_inspection_report);

        applyingDriverVehicleTypeET = view3.findViewById(R.id.et_applying_driver_vehicle_type);
        applyingDriverVehicleMakeET = view3.findViewById(R.id.et_applying_driver_vehicle_make);
        applyingDriverVehicleModelET = view3.findViewById(R.id.et_applying_driver_vehicle_model);
        applyingDriverVehicleYearET = view3.findViewById(R.id.et_applying_driver_vehicle_year);

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            Uri fileUri = data.getData();
                            if (buttonId == 1) {
                                uploadFile(fileUri, "Vehicle_License", uploadApplyingDriverVehicleLicensePB, uploadApplyingDriverVehicleLicenseBtn, viewApplyingDriverVehicleLicenseBtn);
                            } else if (buttonId == 2) {
                                uploadFile(fileUri, "Vehicle_Insurance", uploadApplyingDriverVehicleInsurancePB, uploadApplyingDriverVehicleInsuranceBtn, viewApplyingDriverVehicleInsuranceBtn);
                            } else if (buttonId == 3) {
                                uploadFile(fileUri, "Inspection_Report", uploadApplyingDriverInspectionReportPB, uploadApplyingDriverInspectionReportBtn, viewApplyingDriverInspectionReportBtn);
                            }
                        }
                    }
                }
        );

        // initialize Map that is used to changed the vehicleModels and vehicleModelList when the vehicle make changes
        vehicleModelMap = new HashMap<>();
        vehicleModelMap.put("Ford", R.array.ford_models);
        vehicleModelMap.put("Toyota", R.array.toyota_models);
        vehicleModelMap.put("Chevrolet", R.array.chevrolet_models);
        vehicleModelMap.put("Honda", R.array.honda_models);
        vehicleModelMap.put("BMW", R.array.bmw_models);
        vehicleModelMap.put("Mercedes-Benz", R.array.mercedes_benz_models);
        vehicleModelMap.put("Nissan", R.array.nissan_models);
        vehicleModelMap.put("Volkswagen", R.array.volkswagen_models);
        vehicleModelMap.put("Audi", R.array.audi_models);
        vehicleModelMap.put("Hyundai", R.array.hyundai_models);
        vehicleModelMap.put("Kia", R.array.kia_models);
        vehicleModelMap.put("Subaru", R.array.subaru_models);
        vehicleModelMap.put("Volvo", R.array.volvo_models);
        vehicleModelMap.put("Tesla", R.array.tesla_models);

        // set texts for each list that will show in the spinner
        setItemsTextsForSpinner(vehicleTypesList, R.array.vehicle_types_list);
        setItemsTextsForSpinner(vehicleMakerList, R.array.vehicle_maker_list);
        setItemsTextsForSpinner(vehicleModelList, R.array.ford_models);
        setItemsTextsForSpinner(vehicleYearList, R.array.vehicle_years);

        // set icons for Spinner vehicle types and vehicle models
        vehicleTypeIIconNames = getResources().getStringArray(R.array.vehicle_type_image_names);
        vehicleMakerLogos = getResources().getStringArray(R.array.vehicle_maker_logos);

        applyingDriverVehicleRegistrationNumberET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                if (TextUtils.isEmpty(applyingDriverVehicleRegistrationNumberET.getText().toString())) {
                    applyingDriverVehicleRegistrationNumberET.setError("This field is required");
                } else {
                    if (applyingDriverVehicleRegistrationNumberET.length() >= 4) {
                        if (applyingDriverVehicleRegistrationNumberET.getText().toString().charAt(2) != '.') {
                            applyingDriverVehicleRegistrationNumberET.setError("Registration number must have a dot after the first 2 digits");
                            applyingDriverVehicleRegistrationNumberET.setHint("00.0000");
                            //Toast.makeText(getContext(), "Input registration number as: 00.0000", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        applyingDriverVehicleRegistrationNumberET.setError("Registration number must be at least 3 digits with a dot after the first 2 digits");
                        applyingDriverVehicleRegistrationNumberET.setHint("00.0000");
                        //Toast.makeText(getContext(), "Input registration number as: 00.0000", Toast.LENGTH_LONG).show();

                    }
                }
            }
        });

        uploadApplyingDriverVehicleLicenseBtn.setOnClickListener(v -> {
            buttonId = 1;
            openFilePicker();
        });
        viewApplyingDriverVehicleLicenseBtn.setOnClickListener(view -> viewImageDialog(requireContext(),uploadedApplyingDriverVehicleLicenseURL));

        uploadApplyingDriverVehicleInsuranceBtn.setOnClickListener(v -> {
            buttonId = 2;
            openFilePicker();
        });
        viewApplyingDriverVehicleInsuranceBtn.setOnClickListener(view -> viewImageDialog(requireContext(),uploadedApplyingDriverVehicleInsuranceURL));

        uploadApplyingDriverInspectionReportBtn.setOnClickListener(v -> {
            buttonId = 3;
            openFilePicker();
        });
        viewApplyingDriverInspectionReportBtn.setOnClickListener(view -> viewImageDialog(requireContext(),uploadedApplyingDriverInspectionReportURL));


        // create an adapter for each spinner then use it when an item is selected
        CustomSpinnerAdapter adapterVehicleType = new CustomSpinnerAdapter(requireContext(), vehicleTypesList, vehicleTypeIIconNames, "Select Vehicle Type");
        applyingDriverVehicleTypeSP.setAdapter(adapterVehicleType);
        applyingDriverVehicleTypeSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position != 0) {
                    lastSelected1 = applyingDriverVehicleTypeSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected1);
                } else {
                    lastSelected1 = null;
                }

                selectedVehicleType = applyingDriverVehicleTypeSP.getSelectedItem().toString();

                if (selectedVehicleType.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleType,
                            new EditText[]{applyingDriverVehicleTypeET, applyingDriverVehicleMakeET, applyingDriverVehicleModelET, applyingDriverVehicleYearET},
                            new boolean[]{true, lastSelected2 != null, lastSelected3 != null, lastSelected4 != null}
                            //true or: lastSelected1!=null
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        CustomSpinnerAdapter adapterVehicleMake = new CustomSpinnerAdapter(requireContext(), vehicleMakerList, vehicleMakerLogos,"Select Vehicle Make");
        applyingDriverVehicleMakeSP.setAdapter(adapterVehicleMake);
        applyingDriverVehicleMakeSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected2 = applyingDriverVehicleMakeSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected2);
                } else {
                    lastSelected2 = null;
                }

                selectedVehicleMaker = applyingDriverVehicleMakeSP.getSelectedItem().toString();
                if (selectedVehicleMaker.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleMaker,
                            new EditText[]{applyingDriverVehicleTypeET, applyingDriverVehicleMakeET, applyingDriverVehicleModelET, applyingDriverVehicleYearET},
                            new boolean[]{lastSelected1 != null, true, lastSelected3 != null, lastSelected4 != null}
                    );
                } else {
                    selected2 = true;
                    String selectedMaker = parent.getItemAtPosition(position).toString();
                    Integer modelArrayResId = vehicleModelMap.get(selectedMaker);

                    if (modelArrayResId != null) {
                        Log.i("TAG", "changing the vehicle model items");
                        vehicleModels = getResources().getStringArray(modelArrayResId);
                        setItemsTextsForSpinner(vehicleModelList, modelArrayResId);
                        adapterVehicleModel = new CustomSpinnerAdapter(requireContext(), vehicleModelList, null, "Select Vehicle Model");
                        applyingDriverVehicleModelSP.setAdapter(adapterVehicleModel);
                        lastSelected3 = null;
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        applyingDriverVehicleModelSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected3 = applyingDriverVehicleModelSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected3);
                } else {
                    lastSelected3 = null;
                }

                selectedVehicleModel = applyingDriverVehicleModelSP.getSelectedItem().toString();
                if (selectedVehicleModel.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleModel,
                            new EditText[]{applyingDriverVehicleTypeET, applyingDriverVehicleMakeET, applyingDriverVehicleModelET, applyingDriverVehicleYearET},
                            new boolean[]{lastSelected1 != null, lastSelected2 != null, true, lastSelected4 != null}
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        CustomSpinnerAdapter adapterVehicleYear = new CustomSpinnerAdapter(requireContext(), vehicleYearList, null, "Select Vehicle Year");
        applyingDriverVehicleYearSP.setAdapter(adapterVehicleYear);
        applyingDriverVehicleYearSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected4 = applyingDriverVehicleYearSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected4);
                } else {
                    lastSelected4 = null;
                }

                selectedVehicleYear = applyingDriverVehicleYearSP.getSelectedItem().toString();
                if (selectedVehicleYear.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleYear,
                            new EditText[]{applyingDriverVehicleTypeET, applyingDriverVehicleMakeET, applyingDriverVehicleModelET, applyingDriverVehicleYearET},
                            new boolean[]{lastSelected1 != null, lastSelected2 != null, lastSelected3 != null, true}
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        if (editTextLayout != null) {
            undoBtn.setOnClickListener(v -> {
                Log.d("TAG", "clicked on undo button");
                Log.i("TAG", "showing Spinner Layout and removing EditText Layout");
                spinnersLayout.setVisibility(View.VISIBLE);
                editTextLayout.setVisibility(View.GONE);
            });
        } else {
            Log.e("TAG", "the editTextLayout is null");
        }

        return view3;
    }

    private String getFullName() {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("UserFullName", Context.MODE_PRIVATE);
        return sharedPreferences.getString("fullName", ""); // Default to empty string if not found
    }

    private void openFilePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*"); // Allows all file types initially

        String[] mimeTypes = new String[]{"image/jpeg", "image/png"};
        //String[] mimeTypes = {"application/pdf"};

        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

        filePickerLauncher.launch(intent); // Launch the file picker using the ActivityResultLauncher
    }

    private void uploadFile(Uri fileUri, String fileType, ProgressBar progressBar, Button uploadBtn, Button viewBtn) {

        progressBar.setVisibility(View.VISIBLE);
        uploadBtn.setVisibility(View.GONE);

        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference storageRef = storage.getReference();

        // Get user details for naming the folder
        String userFolderName = getFullName();

        // Create a unique file name inside the user's folder
        String uniqueFileName = fileType + "_" + System.currentTimeMillis() + "_" + fileUri.getLastPathSegment();
        StorageReference fileRef = storageRef.child("jobApplicationsFiles/" + userFolderName + "/" + uniqueFileName);

        // file upload
        UploadTask uploadTask = fileRef.putFile(fileUri);
        uploadTask.addOnFailureListener(exception -> {
            Toast.makeText(getContext(), "Upload failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);
        }).addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
            String downloadUrl = uri.toString();
            switch (fileType) {
                case "Vehicle_License":
                    uploadedApplyingDriverVehicleLicenseURL = downloadUrl;
                    break;
                case "Vehicle_Insurance":
                    uploadedApplyingDriverVehicleInsuranceURL = downloadUrl;
                    break;
                case "Inspection_Report":
                    uploadedApplyingDriverInspectionReportURL = downloadUrl;
                    break;
            }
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

    private void setItemsTextsForSpinner(ArrayList<ListItem> vehicleBlankList, int vehicleBlankArray) {

        vehicleBlankList.clear();

        String[] newVehicleBlank = getResources().getStringArray(vehicleBlankArray);
        for (int index = 0; index < newVehicleBlank.length; index++) {
            vehicleBlankList.add(new ListItem(newVehicleBlank[index], index));
        }
        // String[] vehicleBlank = new String[newVehicleBlank.length];
        // System.arraycopy(newVehicleBlank, 0, vehicleBlank, 0, newVehicleBlank.length);
    }

    // #####1
    // used to remove the word "other" in the TextView
    private void checkIfItHasOther(@NonNull EditText vehicleType1, EditText vehicleMake2, EditText vehicleModel3, EditText vehicleYear4) {

        if ((vehicleType1.getText().toString()).equalsIgnoreCase("Other")) {
            applyingDriverVehicleTypeET.setText("");
        }
        if ((vehicleMake2.getText().toString()).equalsIgnoreCase("Other")) {
            applyingDriverVehicleMakeET.setText("");
        }
        if ((vehicleModel3.getText().toString()).equalsIgnoreCase("Other")) {
            applyingDriverVehicleModelET.setText("");
        }
        if ((vehicleYear4.getText().toString()).equalsIgnoreCase("Other")) {
            applyingDriverVehicleYearET.setText("");
        }
    }

    // check all inputs are valid
    public boolean validateInputs() {
        Log.i("TAG", "validating all data");
        if (validateEditTextFieldsIfItIsNotEmpty(applyingDriverVehicleRegistrationNumberET) && applyingDriverVehicleRegistrationNumberET.getError() == null) {
            if (uploadedApplyingDriverVehicleLicenseURL.isEmpty()) {
                Toast.makeText(getContext(), "Upload a your vehicle license first", Toast.LENGTH_SHORT).show();
                return false;
            } else if (uploadedApplyingDriverVehicleInsuranceURL.isEmpty()) {
                Toast.makeText(getContext(), "Upload a your vehicle insurance first", Toast.LENGTH_SHORT).show();
                return false;
            } else if (editTextLayout.getVisibility() == View.VISIBLE) {
                return validateEditTextFieldsIfItIsNotEmpty(applyingDriverVehicleTypeET, applyingDriverVehicleMakeET, applyingDriverVehicleModelET, applyingDriverVehicleYearET);
            } else if (editTextLayout.getVisibility() == View.GONE) {
                return validateSelections();
            } else if (uploadedApplyingDriverInspectionReportURL.isEmpty()) {
                Toast.makeText(getContext(), "Upload a your driver inspection report first", Toast.LENGTH_SHORT).show();
                return false;
            } else {
                return false;
            }
        } else
            return false;
//        return true;
    }

    // getting data input to save in the database
    public HashMap<String, String> getInputData() {
        Log.i("TAG", "getting data");
        HashMap<String, String> data = new HashMap<>();

        data.put("vehicleRegistrationNumber", applyingDriverVehicleRegistrationNumberET.getText().toString());
        if (editTextLayout.getVisibility() == View.VISIBLE) {
            Log.i("TAG", "getting data from EditText Layout");
            data.put("vehicleType", applyingDriverVehicleTypeET.getText().toString());
            data.put("vehicleMake", applyingDriverVehicleMakeET.getText().toString());
            data.put("vehicleModel", applyingDriverVehicleModelET.getText().toString());
            data.put("vehicleYear", applyingDriverVehicleYearET.getText().toString());
        } else {
            Log.i("TAG", "getting data from Spinner Layout");
            data.put("vehicleType", selectedVehicleType);
            data.put("vehicleMake", selectedVehicleMaker);
            data.put("vehicleModel", selectedVehicleModel);
            data.put("vehicleYear", selectedVehicleYear);
        }
        data.put("vehicleLicenseURLFile", uploadedApplyingDriverVehicleLicenseURL);
        data.put("vehicleInsuranceURLFile", uploadedApplyingDriverVehicleInsuranceURL);
        data.put("inspectionReportURLFile", uploadedApplyingDriverInspectionReportURL);

        return data;
    }

    // check if the EditText is empty
    boolean validateEditTextFieldsIfItIsNotEmpty(@NonNull EditText... fields) {

        boolean isValid = true;

        for (EditText field : fields) {
            field.clearFocus();
            if (field.getText().toString().trim().isEmpty()) {
                field.setError("Please fill in the field");
                isValid = false;
            }
        }
        return isValid;
    }

    // check if all items were selected
    public boolean validateSelections() {
        Log.i("TAG", "validating Spinners selections");
        if (lastSelected1 != null && lastSelected2 != null && lastSelected3 != null && lastSelected4 != null) {
            return true;
        } else if (lastSelected1 == null) {
            Toast.makeText(getContext(), "Please select a vehicle type", Toast.LENGTH_LONG).show();
        } else if (lastSelected2 == null) {
            Toast.makeText(getContext(), "Please select a vehicle make", Toast.LENGTH_LONG).show();
        } else if (lastSelected3 == null) {
            Toast.makeText(getContext(), "Please select a vehicle model", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(getContext(), "Please select a vehicle year", Toast.LENGTH_LONG).show();
        }
        return false;

        // used if i had a hint item (placeholder) added at the beginning of each spinner by using: => spinner.setSelection(0); // set to the hint item after setting the adapter
        // return validateSpinnersIfOptionIsSelected(vehicleTypeSpinner, vehicleMakeSpinner, vehicleModelSpinner, vehicleYearSpinner);
    }

    /**
     * used if i had a hint item (placeholder) added at the beginning of each spinner
     */
    boolean validateSpinnersIfOptionIsSelected(@NonNull Spinner... spinners) {
        boolean isValid = true;

        for (Spinner spinner : spinners) {
            if (spinner.getSelectedItemPosition() == 0) { // assuming 0 is the position for the default "Select" item
                Toast.makeText(getContext(), "Please select an option", Toast.LENGTH_LONG).show();
                isValid = false;
            }
        }
        return isValid;
    }

    // Method to handle 'Other' selection
    private void handleOtherSelection(String selectedValue, EditText[] EditText, boolean[] conditions) {
        Log.d("TAG", "selected other in " + selectedValue);
        Log.i("TAG", "showing EditText Layout and removing Spinner Layout");
        editTextLayout.setVisibility(View.VISIBLE);

        // used to check if the previous spinner had an item selected, if it did the relative text view will have its text....
        updateEditTexts(EditText, conditions);

        // remove 'other' from the TextView
        checkIfItHasOther(EditText[0], EditText[1], EditText[2], EditText[3]);

        // Hide the spinner layout
        spinnersLayout.setVisibility(View.GONE);
    }

    // Method to update text views based on last selected values
    private void updateEditTexts(EditText[] editTexts, boolean[] conditions) {
        if (conditions[0] && lastSelected1 != null) {
            editTexts[0].setText(selectedVehicleType);
        }
        if (conditions[1] && lastSelected2 != null) {
            editTexts[1].setText(selectedVehicleMaker);
        }
        if (conditions[2] && lastSelected3 != null) {
            editTexts[2].setText(selectedVehicleModel);
        }
        if (conditions[3] && lastSelected4 != null) {
            editTexts[3].setText(selectedVehicleYear);
        }
    }

    // Method to set common spinner logic
    private void setupSpinner(Spinner spinner, int selectedIndex, AdapterView.OnItemSelectedListener listener) {
        spinner.setOnItemSelectedListener(listener);
    }

    //before change:
    /*
vehicleTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position != 0) {
                    lastSelected1 = vehicleTypeSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected1);
                } else {
                    lastSelected1 = null;
                }

                selectedVehicleType = vehicleTypeSpinner.getSelectedItem().toString();

                if (selectedVehicleType.equalsIgnoreCase("Other")) {
                    Log.d("TAG", "selected other in vehicle type");
                    Log.i("TAG", "showing EditText Layout and removing Spinner Layout");
                    editTextLayout.setVisibility(View.VISIBLE);
                    // #####1
                    // used to check if the previous spinner had an item selected, if it did the relative text view will have its text....
                    vehicleType.setText(selectedVehicleType);
                    // OR // if (lastSelected1!=null) {vehicleType.setText(selectedVehicleType);}
                    if (lastSelected2 != null) {
                        vehicleMake.setText(selectedVehicleMaker);
                    }
                    if (lastSelected3 != null && selected2) {
                        vehicleModel.setText(selectedVehicleModel);
                    }
                    if (lastSelected4 != null) {
                        vehicleYear.setText(selectedVehicleYear);
                    }
                    // used to remove the word "other" in the TextView
                    checkIfItHasOther(vehicleType, vehicleMake, vehicleModel, vehicleYear);
                    spinnersLayout.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });





vehicleMakeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                if (position != 0) {
                    lastSelected2 = vehicleMakeSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected2);
                } else {
                    lastSelected2 = null;
                }


                selectedVehicleMaker = vehicleMakeSpinner.getSelectedItem().toString();

                // used to check if the previous spinner had an item selected, if it did the relative text view will have its text....
                if (selectedVehicleMaker.equalsIgnoreCase("Other")) {
                    Log.d("TAG", "selected other in vehicle make");
                    Log.i("TAG", "showing EditText Layout and removing Spinner Layout");
                    editTextLayout.setVisibility(View.VISIBLE);
                    // #####1
                    selected2 = false;
                    if (lastSelected1 != null) {
                        vehicleType.setText(selectedVehicleType);
                    }
                    vehicleMake.setText(selectedVehicleMaker);
                    if (lastSelected4 != null) {
                        vehicleYear.setText(selectedVehicleYear);
                    }
                    checkIfItHasOther(vehicleType, vehicleMake, vehicleModel, vehicleYear);
                    spinnersLayout.setVisibility(View.GONE);
                } else {
                    // #####1
                    selected2 = true;
                    String selectedMaker = parent.getItemAtPosition(position).toString();
                    Integer modelArrayResId = vehicleModelMap.get(selectedMaker);

                    if (modelArrayResId != null) {
                        Log.i("TAG", "changing the vehicle model items");

                        // update the model spinner with the new model list
                        vehicleModels = getResources().getStringArray(modelArrayResId);
                        setItemsTextsForSpinner(vehicleModelList, modelArrayResId);
                        adapterVehicleModel = new CustomSpinnerAdapter(requireContext(), vehicleModelList, null, 3);
                        vehicleModelSpinner.setAdapter(adapterVehicleModel);
                        // #####1

                        lastSelected3 = null;
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });




vehicleModelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position != 0) {
                    lastSelected3 = vehicleModelSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected3);
                } else {
                    lastSelected3 = null;
                }

                selectedVehicleModel = vehicleModelSpinner.getSelectedItem().toString();

                if (selectedVehicleModel.equalsIgnoreCase("Other")) {
                    Log.d("TAG", "selected other in vehicle make");
                    Log.i("TAG", "showing EditText Layout and removing Spinner Layout");
                    editTextLayout.setVisibility(View.VISIBLE);
                    // #####1
                    if (lastSelected1 != null) {
                        vehicleType.setText(selectedVehicleType);
                    }
                    if (lastSelected2 != null) {
                        vehicleMake.setText(selectedVehicleMaker);
                    }
                    vehicleModel.setText(selectedVehicleModel);
                    if (lastSelected4 != null) {
                        vehicleYear.setText(selectedVehicleYear);
                    }
                    checkIfItHasOther(vehicleType, vehicleMake, vehicleModel, vehicleYear);
                    spinnersLayout.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });




vehicleYearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                if (position != 0) {
                    lastSelected4 = vehicleYearSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected4);
                } else {
                    lastSelected4 = null;
                }


                selectedVehicleYear = vehicleYearSpinner.getSelectedItem().toString();

                if (selectedVehicleYear.equalsIgnoreCase("Other")) {
                    Log.d("TAG", "selected other in vehicle make");
                    Log.i("TAG", "showing EditText Layout and removing Spinner Layout");
                    editTextLayout.setVisibility(View.VISIBLE);
                    // #####1
                    if (lastSelected1 != null) {
                        vehicleType.setText(selectedVehicleType);
                    }
                    if (lastSelected2 != null) {
                        vehicleMake.setText(selectedVehicleMaker);
                    }
                    if (lastSelected3 != null && selected2) {
                        vehicleModel.setText(selectedVehicleModel);
                    }
                    vehicleYear.setText(selectedVehicleYear);
                    checkIfItHasOther(vehicleType, vehicleMake, vehicleModel, vehicleYear);
                    spinnersLayout.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
*/

    //after change:
    /*
    improved version (unified redundant functions into one method).. but one thing is messing, where the fragment moves on when the first item is selected:

        vehicleTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position != 0) {
                    lastSelected1 = vehicleTypeSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected1);
                } else {
                    lastSelected1 = null;
                }

                selectedVehicleType = vehicleTypeSpinner.getSelectedItem().toString();

                if (selectedVehicleType.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleType,
                            vehicleTypeSpinner,
                            new EditText[]{vehicleType, vehicleMake, vehicleModel, vehicleYear},
                            new boolean[]{true, lastSelected2 != null, lastSelected3 != null, lastSelected4 != null}
                            //true or: lastSelected1!=null
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        CustomSpinnerAdapter adapterVehicleMake = new CustomSpinnerAdapter(requireContext(), vehicleMakerList, vehicleMakerLogos, 2);
        vehicleMakeSpinner.setAdapter(adapterVehicleMake);

        vehicleMakeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected2 = vehicleMakeSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected2);
                } else {
                    lastSelected2 = null;
                }

                selectedVehicleMaker = vehicleMakeSpinner.getSelectedItem().toString();
                if (selectedVehicleMaker.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleMaker,
                            vehicleMakeSpinner,
                            new EditText[]{vehicleType, vehicleMake, vehicleModel, vehicleYear},
                            new boolean[]{lastSelected1 != null, true, lastSelected3 != null, lastSelected4 != null}
                    );
                } else {
                    selected2 = true;
                    String selectedMaker = parent.getItemAtPosition(position).toString();
                    Integer modelArrayResId = vehicleModelMap.get(selectedMaker);

                    if (modelArrayResId != null) {
                        Log.i("TAG", "changing the vehicle model items");
                        vehicleModels = getResources().getStringArray(modelArrayResId);
                        setItemsTextsForSpinner(vehicleModelList, modelArrayResId);
                        adapterVehicleModel = new CustomSpinnerAdapter(requireContext(), vehicleModelList, null, 3);
                        vehicleModelSpinner.setAdapter(adapterVehicleModel);
                        lastSelected3 = null;
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        vehicleModelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected3 = vehicleModelSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected3);
                } else {
                    lastSelected3 = null;
                }

                selectedVehicleModel = vehicleModelSpinner.getSelectedItem().toString();
                if (selectedVehicleModel.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleModel,
                            vehicleModelSpinner,
                            new EditText[]{vehicleType, vehicleMake, vehicleModel, vehicleYear},
                            new boolean[]{lastSelected1 != null, lastSelected2 != null, true, lastSelected4 != null}
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        CustomSpinnerAdapter adapterVehicleYear = new CustomSpinnerAdapter(requireContext(), vehicleYearList, null, 4);
        vehicleYearSpinner.setAdapter(adapterVehicleYear);

        vehicleYearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected4 = vehicleYearSpinner.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected4);
                } else {
                    lastSelected4 = null;
                }

                selectedVehicleYear = vehicleYearSpinner.getSelectedItem().toString();
                if (selectedVehicleYear.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleYear,
                            vehicleYearSpinner,
                            new EditText[]{vehicleType, vehicleMake, vehicleModel, vehicleYear},
                            new boolean[]{lastSelected1 != null, lastSelected2 != null, lastSelected3 != null, true}
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


//-------------

    // Method to handle 'Other' selection
    private void handleOtherSelection(String selectedValue, Spinner spinner, EditText[] EditText, boolean[] conditions) {
        Log.d("TAG", "selected other in " + selectedValue);
        Log.i("TAG", "showing EditText Layout and removing Spinner Layout");
        editTextLayout.setVisibility(View.VISIBLE);

        // used to check if the previous spinner had an item selected, if it did the relative text view will have its text....
        updateEditTexts(EditText, conditions);

        // remove 'other' from the TextView
        checkIfItHasOther(EditText[0], EditText[1], EditText[2], EditText[3]);

        // Hide the spinner layout
        spinnersLayout.setVisibility(View.GONE);
    }

    // Method to update text views based on last selected values
    private void updateEditTexts(EditText[] editTexts, boolean[] conditions) {
        if (conditions[0] && lastSelected1 != null) {
            editTexts[0].setText(selectedVehicleType);
        }
        if (conditions[1] && lastSelected2 != null) {
            editTexts[1].setText(selectedVehicleMaker);
        }
        if (conditions[2] && lastSelected3 != null) {
            editTexts[2].setText(selectedVehicleModel);
        }
        if (conditions[3] && lastSelected4 != null) {
            editTexts[3].setText(selectedVehicleYear);
        }
    }

    // Method to set common spinner logic
    private void setupSpinner(Spinner spinner, int selectedIndex, AdapterView.OnItemSelectedListener listener) {
        spinner.setOnItemSelectedListener(listener);
    }
*/

    // for InputValidationUtils.java.... i realized that this code causes to move to the next fragment while there is an error on the EditText... Need to solve the problem or delete
    /*
            vehicleRegistrationNumberEditText.setOnFocusChangeListener((v, b) -> {
                InputValidationUtils.validateVehicleRegNum(vehicleRegistrationNumberEditText, b);
            });

//-------------


        // check all inputs are valid
        public boolean validateInputs() {
            Log.i("TAG", "validating all data");
            boolean isVehicleRegistrationValid = InputValidationUtils.validateEditTextFieldsIfItIsNotEmpty(vehicleRegistrationNumberEditText);
            if (isVehicleRegistrationValid && vehicleRegistrationNumberEditText.getError() == null) {
                if (editTextLayout.getVisibility() == View.VISIBLE) {
                    return InputValidationUtils.validateEditTextFieldsIfItIsNotEmpty(vehicleType, vehicleMake, vehicleModel, vehicleYear);
                } else {
                    return validateSelections(); // Assuming this method handles spinner validations
                }
            }
            return false;
        }

        // getting data input to save in the database
        public String[] getInputData() {
            if (editTextLayout.getVisibility() == View.VISIBLE) {
                Log.i("TAG", "getting data from EditText Layout");
                return InputValidationUtils.getInputDataFromEditTexts(vehicleRegistrationNumberEditText, vehicleType, vehicleMake, vehicleModel, vehicleYear);
            }
            Log.i("TAG", "getting data from Spinner Layout");
            return new String[]{
                    vehicleRegistrationNumberEditText.getText().toString(),
                    selectedVehicleType,
                    selectedVehicleMaker,
                    selectedVehicleModel,
                    selectedVehicleYear
            };
        }
     */
}