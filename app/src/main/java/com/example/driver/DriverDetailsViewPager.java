package com.example.driver;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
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
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;

// a lot of the code is similar to ApplyingDriverSignUpFragment3.java... create a SpinnersUtils for them
public class DriverDetailsViewPager extends Fragment {

    FirebaseUser driverUser;

    TextView profileIdTV, profileFullNameTV, profileEmailTV, profilePhoneNumTV, profileBirthDateTV, profileLocationTV, profileIbanTV, profileJobExperienceTV, profileVehicleInfoTV, profileVehicleRegNumTV;
    EditText profileEmailET, profilePhoneNumET, profileLocationET, profileIbanET, profileVehicleRegNumET;
    Spinner profileVehicleTypeSP, profileVehicleMakeSP, profileVehicleModelSP, profileVehicleYearSP;
    EditText vehicleTypeET, vehicleMakeET, vehicleModelET, vehicleYearET;
    String profileVehicleLicenseURL, ProfileVehicleInspectionReportURL;
    Button viewVehicleLicenseBtn, updateVehicleLicenseBtn, viewInspectionReportBtn, updateInspectionReportBtn, undoBtn, editProfileBtn, saveProfileEditBtn, cancelProfileEditBtn;
    boolean isUploadingVehicleLicense;
    ProgressBar updateVehicleLicensePB, updateInspectionReportPB;
    String uploadedVehicleLicenseURL = "", uploadedInspectionReportURL = "";
    LinearLayout vehiclesSpinnersLayout, vehiclesEditTextsLayout, saveOrCancelBtnsLayout;
    String lastSelected1, lastSelected2, lastSelected3, lastSelected4;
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

    Driver driver;
    DatabaseReference driversDatabaseRef;
    private ActivityResultLauncher<Intent> filePickerLauncher;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.driver_profile_details_viewpager, container, false);

        driversDatabaseRef = FirebaseDatabase.getInstance().getReference("Drivers");
        driverUser = FirebaseAuth.getInstance().getCurrentUser();

        viewVehicleLicenseBtn = view.findViewById(R.id.btn_view_vehicle_license);
        updateVehicleLicenseBtn = view.findViewById(R.id.btn_update_vehicle_license);
        viewInspectionReportBtn = view.findViewById(R.id.btn_view_inspection_report);
        updateInspectionReportBtn = view.findViewById(R.id.btn_update_inspection_report);
        updateVehicleLicensePB = view.findViewById(R.id.pb_update_vehicle_license);
        updateInspectionReportPB = view.findViewById(R.id.pb_update_inspection_report);
        editProfileBtn = view.findViewById(R.id.btn_driver_request_edit_profile);
        saveProfileEditBtn = view.findViewById(R.id.btn_save_driver_profile_edit);
        cancelProfileEditBtn = view.findViewById(R.id.btn_cancel_driver_profile_edit);

        profileIdTV = view.findViewById(R.id.tv_driver_profile_employee_id);
        profileFullNameTV = view.findViewById(R.id.tv_driver_profile_full_name);
        profileEmailTV = view.findViewById(R.id.tv_driver_profile_email);
        profilePhoneNumTV = view.findViewById(R.id.tv_driver_profile_phone_number);
        profileBirthDateTV = view.findViewById(R.id.tv_driver_profile_birth_date);
        profileLocationTV = view.findViewById(R.id.tv_driver_profile_location);
        profileIbanTV = view.findViewById(R.id.tv_driver_profile_iban);
        profileJobExperienceTV = view.findViewById(R.id.tv_driver_profile_years_of_experience);
        profileVehicleInfoTV = view.findViewById(R.id.tv_driver_profile_vehicle_info);
        profileVehicleRegNumTV = view.findViewById(R.id.tv_driver_profile_vehicle_reg_num);

        profileEmailET = view.findViewById(R.id.et_driver_profile_email);
        profilePhoneNumET = view.findViewById(R.id.et_driver_profile_phone_number);
        profileLocationET = view.findViewById(R.id.et_driver_profile_location);
        profileIbanET = view.findViewById(R.id.et_driver_profile_iban);
        profileVehicleRegNumET = view.findViewById(R.id.et_driver_profile_vehicle_reg_num);

        FrameLayout ibanFrameLayout = view.findViewById(R.id.driver_profile_iban_frame_layout);
        //ImageView eyeIcon = view.findViewById(R.id.eye_icon);


        profileVehicleTypeSP = view.findViewById(R.id.sp_driver_profile_vehicle_type);
        profileVehicleMakeSP = view.findViewById(R.id.sp_driver_profile_vehicle_make);
        profileVehicleModelSP = view.findViewById(R.id.sp_driver_profile_vehicle_model);
        profileVehicleYearSP = view.findViewById(R.id.sp_driver_profile_vehicle_year);

        // initialize the EditText fields
        vehicleTypeET = view.findViewById(R.id.et_driver_vehicle_type);
        vehicleMakeET = view.findViewById(R.id.et_driver_vehicle_make);
        vehicleModelET = view.findViewById(R.id.et_driver_vehicle_model);
        vehicleYearET = view.findViewById(R.id.et_driver_vehicle_year);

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


        vehiclesSpinnersLayout = view.findViewById(R.id.driver_profile_spinners_layout);
        vehiclesEditTextsLayout = view.findViewById(R.id.vehicles_edit_texts);
        saveOrCancelBtnsLayout = view.findViewById(R.id.linear_layout_save_or_cancel_driver_profile_edit);
        undoBtn = view.findViewById(R.id.btn_undo);

        Bundle args = getArguments();
        if (args != null) {

            driver = getArguments().getParcelable("driver"); // Or getSerializable

            Log.d("driver.toString()", driver.toString());

            profileFullNameTV.setText(driver.getPersonalInfo().getFullName());
            Log.d("profileFullNameTV", profileFullNameTV.getText().toString());
            profileEmailTV.setText(driver.getPersonalInfo().getEmail());
            Log.d("profileEmailTV", profileEmailTV.getText().toString());
            profilePhoneNumTV.setText(driver.getPersonalInfo().getPhoneNumber());
            profileBirthDateTV.setText(driver.getPersonalInfo().getDateOfBirth());
            profileLocationTV.setText(driver.getPersonalInfo().getLocation());
            profileIbanTV.setText(driver.getPersonalInfo().getIban());
            String xp = driver.getPersonalInfo().getYearsOfExperience();
            String years = xp.replaceAll(" years", "");
            profileJobExperienceTV.setText(years);
            profileVehicleInfoTV.setText(driver.getPersonalInfo().getVehicleInfo());
            profileVehicleRegNumTV.setText(driver.getPersonalInfo().getVehicleRegistrationNumber());

//            profileFullNameTV.setText(args.getString("driverName"));
//            profileEmailTV.setText(args.getString("driverEmail"));
//            profilePhoneNumTV.setText(args.getString("driverPhoneNumber"));
//            profileBirthDateTV.setText(args.getString("driverDateOfBirth"));
//            profileLocationTV.setText(args.getString("driverLocation"));
//            profileIbanTV.setText(args.getString("driverIban"));
//            String xp = args.getString("driverYearsOfExperience");
//            String years = xp.replaceAll(" years", "");
//            profileJobExperienceTV.setText(years);
//            profileVehicleInfoTV.setText(args.getString("driverVehicleInfo"));
//            profileVehicleRegNumTV.setText(args.getString("driverVehicleRegistrationNumber"));
//
//            profileVehicleLicenseURL = args.getString("driverVehicleLicenseURLFile");
//            ProfileVehicleInspectionReportURL = args.getString("driverVehicleInsuranceURLFile");
        }

        // Initialize the file picker launcher
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            Uri fileUri = data.getData();
                            // Call uploadFile method with the fileUri and the type of file
                            if (isUploadingVehicleLicense) {
                                uploadFile(fileUri, "vehicle_license", updateVehicleLicensePB, updateVehicleLicenseBtn, viewVehicleLicenseBtn);
                            } else {
                                uploadFile(fileUri, "inspection_report", updateInspectionReportPB, updateInspectionReportBtn, viewInspectionReportBtn);
                            }
                        }
                    }
                }
        );

        editProfileBtn.setOnClickListener(view1 -> {

            profileEmailET.setText(profileEmailTV.getText());
            profilePhoneNumET.setText(profilePhoneNumTV.getText());
            profileLocationET.setText(profileLocationTV.getText());
            profileIbanET.setText(profileIbanTV.getText());
            profileVehicleRegNumET.setText(profileVehicleRegNumTV.getText());

            profileEmailET.setVisibility(View.VISIBLE);
            profileEmailTV.setVisibility(View.GONE);

            profilePhoneNumET.setVisibility(View.VISIBLE);
            profilePhoneNumTV.setVisibility(View.GONE);

            profileLocationET.setVisibility(View.VISIBLE);
            profileLocationTV.setVisibility(View.GONE);

            ibanFrameLayout.setVisibility(View.VISIBLE);
            profileIbanTV.setVisibility(View.GONE);

            profileVehicleRegNumET.setVisibility(View.VISIBLE);
            profileVehicleRegNumTV.setVisibility(View.GONE);

            updateVehicleLicenseBtn.setVisibility(View.VISIBLE);
            viewVehicleLicenseBtn.setVisibility(View.GONE);

            updateInspectionReportBtn.setVisibility(View.VISIBLE);
            viewInspectionReportBtn.setVisibility(View.GONE);

            vehiclesSpinnersLayout.setVisibility(View.VISIBLE);
            profileVehicleInfoTV.setVisibility(View.GONE);

            saveOrCancelBtnsLayout.setVisibility(View.VISIBLE);
            editProfileBtn.setVisibility(View.GONE);
        });

        profileEmailET.setOnFocusChangeListener((v, b) -> {
            InputValidationUtils.validateEmail(profileEmailET, b);
        });

        profilePhoneNumET.setOnFocusChangeListener((v, b) -> {
            InputValidationUtils.validatePhoneNumber(profilePhoneNumET, b);
        });

        // Set onTouchListener to handle the click event on the drawable
        profileLocationET.setOnTouchListener((v, event) -> {
            InputValidationUtils.validateLocationOnT(profileLocationET, event, requireContext(), requireActivity());
            return false; // Return false to allow other touch events to be processed

        });

        profileLocationET.setOnFocusChangeListener((v, b) -> {
            InputValidationUtils.validateLocation(profileLocationET, b);
        });


        // OnTouchListener for eye icon toggle
//        eyeIcon.setOnClickListener(v -> {
//            // Toggle password visibility
//            if (profileIbanET.getInputType() == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
//                profileIbanET.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
//                eyeIcon.setImageResource(R.drawable.toggle_visibility_off_ic);
//            } else {
//                profileIbanET.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
//                eyeIcon.setImageResource(R.drawable.toggle_visibility_on_ic);
//            }
//            profileIbanET.setSelection(profileIbanET.length());
//        });

// Focus change listener for validation
        profileIbanET.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String iban = profileIbanET.getText().toString();
                boolean isValid = InputValidationUtils.isIbanValid(profileIbanET);

                // Skip validation if empty and focus lost for the first time
                if (iban.isEmpty() && profileIbanET.hasFocus()) {
                    return; // Do nothing
                }

                if (iban.isEmpty() || !isValid) {
                    profileIbanET.setError(iban.isEmpty() ? "This field is required" : "Invalid IBAN");
                    //eyeIcon.setTranslationX(-50); // Move 50dp to the left
                } else {
                    profileIbanET.setError(null); // Clear the error
                    //eyeIcon.setTranslationX(0); // Reset to default position
                }
            }
        });

        profileVehicleRegNumET.setOnFocusChangeListener((v, b) -> {
            InputValidationUtils.validateVehicleRegNum(profileVehicleRegNumET, b);
        });

        // create an adapter for each spinner then use it when an item is selected
        CustomSpinnerAdapter adapterVehicleType = new CustomSpinnerAdapter(requireContext(), vehicleTypesList, vehicleTypeIIconNames, "Select Vehicle Type");
        profileVehicleTypeSP.setAdapter(adapterVehicleType);

        profileVehicleTypeSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position != 0) {
                    lastSelected1 = profileVehicleTypeSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected1);
                } else {
                    lastSelected1 = null;
                }

                selectedVehicleType = profileVehicleTypeSP.getSelectedItem().toString();

                if (selectedVehicleType.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleType,
                            profileVehicleTypeSP,
                            new EditText[]{vehicleTypeET, vehicleMakeET, vehicleModelET, vehicleYearET},
                            new boolean[]{true, lastSelected2 != null, lastSelected3 != null, lastSelected4 != null}
                            //true or: lastSelected1!=null
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        CustomSpinnerAdapter adapterVehicleMake = new CustomSpinnerAdapter(requireContext(), vehicleMakerList, vehicleMakerLogos, "Select Vehicle Make");
        profileVehicleMakeSP.setAdapter(adapterVehicleMake);

        profileVehicleMakeSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected2 = profileVehicleMakeSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected2);
                } else {
                    lastSelected2 = null;
                }

                selectedVehicleMaker = profileVehicleMakeSP.getSelectedItem().toString();
                if (selectedVehicleMaker.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleMaker,
                            profileVehicleMakeSP,
                            new EditText[]{vehicleTypeET, vehicleMakeET, vehicleModelET, vehicleYearET},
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
                        profileVehicleModelSP.setAdapter(adapterVehicleModel);
                        lastSelected3 = null;
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        profileVehicleModelSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected3 = profileVehicleModelSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected3);
                } else {
                    lastSelected3 = null;
                }

                selectedVehicleModel = profileVehicleModelSP.getSelectedItem().toString();
                if (selectedVehicleModel.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleModel,
                            profileVehicleModelSP,
                            new EditText[]{vehicleTypeET, vehicleMakeET, vehicleModelET, vehicleYearET},
                            new boolean[]{lastSelected1 != null, lastSelected2 != null, true, lastSelected4 != null}
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        CustomSpinnerAdapter adapterVehicleYear = new CustomSpinnerAdapter(requireContext(), vehicleYearList, null, "Select Vehicle Year");
        profileVehicleYearSP.setAdapter(adapterVehicleYear);

        profileVehicleYearSP.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    lastSelected4 = profileVehicleYearSP.getSelectedItem().toString();
                    Log.d("TAG", "selected: " + lastSelected4);
                } else {
                    lastSelected4 = null;
                }

                selectedVehicleYear = profileVehicleYearSP.getSelectedItem().toString();
                if (selectedVehicleYear.equalsIgnoreCase("Other")) {
                    handleOtherSelection(
                            selectedVehicleYear,
                            profileVehicleYearSP,
                            new EditText[]{vehicleTypeET, vehicleMakeET, vehicleModelET, vehicleYearET},
                            new boolean[]{lastSelected1 != null, lastSelected2 != null, lastSelected3 != null, true}
                    );
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        viewVehicleLicenseBtn.setOnClickListener(view1 -> viewImageDialog(requireContext(), driver.getPersonalInfo().getVehicleLicenseURLFile()));
        updateVehicleLicenseBtn.setOnClickListener(v -> {
            isUploadingVehicleLicense = true;
            openFilePicker();
        });

        viewInspectionReportBtn.setOnClickListener(view1 -> viewImageDialog(requireContext(), driver.getPersonalInfo().getInspectionReportURLFile()));
        updateInspectionReportBtn.setOnClickListener(v -> {
            isUploadingVehicleLicense = false;
            openFilePicker();
        });

        saveProfileEditBtn.setOnClickListener(view1 -> {

            profileEmailET.clearFocus();
            profileIbanET.clearFocus();
            profilePhoneNumET.clearFocus();
            profileLocationET.clearFocus();
            profileVehicleRegNumET.clearFocus();

            // check if any field has an error
            if (!areFieldsValid()) {
                Toast.makeText(getContext(), "Please correct errors in the form before saving.", Toast.LENGTH_LONG).show();
                return; // do not proceed if there are errors
            }


            if (profileEmailTV.getText().toString().equals(profileEmailET.getText().toString())
                    && profilePhoneNumTV.getText().toString().equals(profilePhoneNumET.getText().toString())
                    && profileLocationTV.getText().toString().equals(profileLocationET.getText().toString())
                    && profileIbanTV.getText().toString().equals(profileIbanET.getText().toString())
                    && profileVehicleInfoTV.getText().toString().equals(Arrays.toString(getVehicleInfo()))
                    && profileVehicleRegNumTV.getText().toString().equals(profileVehicleRegNumET.getText().toString())) {
                Toast.makeText(getContext(), "data did not get modified", Toast.LENGTH_LONG).show();
            } else {
                profileEmailTV.setText(profileEmailET.getText().toString());
                profilePhoneNumTV.setText(profilePhoneNumET.getText().toString());
                profileLocationTV.setText(profileLocationET.getText().toString());
                profileIbanTV.setText(profileIbanET.getText().toString());
                profileVehicleInfoTV.setText(Arrays.toString(getVehicleInfo()));
                profileVehicleRegNumTV.setText(profileVehicleRegNumET.getText().toString());
                // upload images

                profileEmailET.setVisibility(View.GONE);
                profileEmailTV.setVisibility(View.VISIBLE);

                profilePhoneNumET.setVisibility(View.GONE);
                profilePhoneNumTV.setVisibility(View.VISIBLE);

                profileLocationET.setVisibility(View.GONE);
                profileLocationTV.setVisibility(View.VISIBLE);

                ibanFrameLayout.setVisibility(View.GONE);
                profileIbanTV.setVisibility(View.VISIBLE);

                profileVehicleRegNumET.setVisibility(View.GONE);
                profileVehicleRegNumTV.setVisibility(View.VISIBLE);

                updateVehicleLicenseBtn.setVisibility(View.GONE);
                viewVehicleLicenseBtn.setVisibility(View.VISIBLE);

                updateInspectionReportBtn.setVisibility(View.GONE);
                viewInspectionReportBtn.setVisibility(View.VISIBLE);

                vehiclesSpinnersLayout.setVisibility(View.GONE);
                profileVehicleInfoTV.setVisibility(View.VISIBLE);

                saveOrCancelBtnsLayout.setVisibility(View.GONE);
                editProfileBtn.setVisibility(View.VISIBLE);

                updateDataToFireBase();

                Log.d("Edit Profile Result", Arrays.toString(getInputData()));
            }

        });

        cancelProfileEditBtn.setOnClickListener(view1 -> {

            profileEmailET.clearFocus();
            profileIbanET.clearFocus();
            profilePhoneNumET.clearFocus();
            profileLocationET.clearFocus();
            profileVehicleRegNumET.clearFocus();

            profileEmailET.setError(null);
            profileEmailET.setVisibility(View.GONE);
            profileEmailTV.setVisibility(View.VISIBLE);


            profilePhoneNumET.setError(null);
            profilePhoneNumET.setVisibility(View.GONE);
            profilePhoneNumTV.setVisibility(View.VISIBLE);

            profileLocationET.setError(null);
            profileLocationET.setVisibility(View.GONE);
            profileLocationTV.setVisibility(View.VISIBLE);

            profileIbanET.setError(null);
            ibanFrameLayout.setVisibility(View.GONE);
            profileIbanTV.setVisibility(View.VISIBLE);

            profileVehicleRegNumET.setError(null);
            profileVehicleRegNumET.setVisibility(View.GONE);
            profileVehicleRegNumTV.setVisibility(View.VISIBLE);

            updateVehicleLicenseBtn.setVisibility(View.GONE);
            viewVehicleLicenseBtn.setVisibility(View.VISIBLE);

            updateInspectionReportBtn.setVisibility(View.GONE);
            viewInspectionReportBtn.setVisibility(View.VISIBLE);

            vehiclesSpinnersLayout.setVisibility(View.GONE);
            profileVehicleInfoTV.setVisibility(View.VISIBLE);

            saveOrCancelBtnsLayout.setVisibility(View.GONE);
            editProfileBtn.setVisibility(View.VISIBLE);
        });

        if (vehiclesEditTextsLayout != null) {
            undoBtn.setOnClickListener(v -> {
                Log.d("TAG", "clicked on undo button");
                Log.i("TAG", "showing Spinner Layout and removing EditText Layout");
                vehiclesSpinnersLayout.setVisibility(View.VISIBLE);
                vehiclesEditTextsLayout.setVisibility(View.GONE);
            });
        } else {
            Log.e("TAG", "the editTextLayout is null");
        }

        return view;
    }

    private void setItemsTextsForSpinner(ArrayList<ListItem> vehicleBlankList, int vehicleBlankArray) {

        vehicleBlankList.clear();

        String[] newVehicleBlank = getResources().getStringArray(vehicleBlankArray);
        for (int index = 0; index < newVehicleBlank.length; index++) {
            vehicleBlankList.add(new ListItem(newVehicleBlank[index], index));
        }
//        String[] vehicleBlank = new String[newVehicleBlank.length];
//        System.arraycopy(newVehicleBlank, 0, vehicleBlank, 0, newVehicleBlank.length);
    }

    // Method to handle 'Other' selection
    private void handleOtherSelection(String selectedValue, Spinner spinner, EditText[] EditText, boolean[] conditions) {
        Log.d("TAG", "selected other in " + selectedValue);
        Log.i("TAG", "showing EditText Layout and removing Spinner Layout");
        vehiclesEditTextsLayout.setVisibility(View.VISIBLE);

        // used to check if the previous spinner had an item selected, if it did the relative text view will have its text....
        updateEditTexts(EditText, conditions);

        // remove 'other' from the TextView
        checkIfItHasOther(EditText[0], EditText[1], EditText[2], EditText[3]);

        // Hide the spinner layout
        vehiclesSpinnersLayout.setVisibility(View.GONE);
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

    // #####1
    // used to remove the word "other" in the TextView
    private void checkIfItHasOther(@NonNull EditText vehicleType1, EditText vehicleMake2, EditText vehicleModel3, EditText vehicleYear4) {

        if ((vehicleType1.getText().toString()).equalsIgnoreCase("Other")) {
            vehicleTypeET.setText("");
        }
        if ((vehicleMake2.getText().toString()).equalsIgnoreCase("Other")) {
            vehicleMakeET.setText("");
        }
        if ((vehicleModel3.getText().toString()).equalsIgnoreCase("Other")) {
            vehicleModelET.setText("");
        }
        if ((vehicleYear4.getText().toString()).equalsIgnoreCase("Other")) {
            vehicleYearET.setText("");
        }
    }

    private boolean areFieldsValid() {
        boolean isValid = true;

        // Check if each field has no errors
        if (profileEmailET.getError() != null) isValid = false;
        if (profilePhoneNumET.getError() != null) isValid = false;
        if (profileLocationET.getError() != null) isValid = false;
        if (profileIbanET.getError() != null) {
            if (!InputValidationUtils.isIbanValid(profileIbanET)) isValid = false;
        }
        if (profileVehicleRegNumET.getError() != null) isValid = false;
        if (uploadedVehicleLicenseURL.isEmpty()) isValid = false;
        if (uploadedInspectionReportURL.isEmpty()) isValid = false;

        return isValid;
    }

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

    // check all inputs are valid
    public boolean validateInputs() {
        Log.i("TAG", "validating all data");
        if (vehiclesEditTextsLayout.getVisibility() == View.VISIBLE) {
            return validateEditTextFieldsIfItIsNotEmpty(vehicleTypeET, vehicleMakeET, vehicleModelET, vehicleYearET);
        } else {
            return validateSelections();
        }
    }

    // getting data input to save in the database
    public String[] getInputData() {

        if (areFieldsValid()) {
            return new String[]{
                    profileEmailET.getText().toString(),
                    profilePhoneNumET.getText().toString(),
                    profileLocationET.getText().toString(),
                    profileIbanET.getText().toString(),
                    Arrays.toString(getVehicleInfo()),
                    profileVehicleRegNumET.getText().toString(),
                    uploadedVehicleLicenseURL,
                    uploadedInspectionReportURL
            };
        }
        return null;

    }

    public String[] getVehicleInfo() {
        if (vehiclesEditTextsLayout.getVisibility() == View.VISIBLE) {
            Log.i("TAG", "getting data from EditText Layout");
            return new String[]{
                    vehicleTypeET.getText().toString(),
                    vehicleMakeET.getText().toString(),
                    vehicleModelET.getText().toString(),
                    vehicleYearET.getText().toString(),
            };
        } else {
            Log.i("TAG", "getting data from Spinner Layout");
            return new String[]{
                    selectedVehicleType,
                    selectedVehicleMaker,
                    selectedVehicleModel,
                    selectedVehicleYear,
            };
        }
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

    public void updateDataToFireBase() {
        // Reference to Firebase Realtime Database
        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference();

        // Define the path to the specific customer and the personalInfo node
        DatabaseReference personalInfoRef = databaseRef.child("Customer").child(driverUser.getUid()).child("personalInfo");


        // Create a map to hold the updated values
        Map<String, Object> updates = new HashMap<>();
        updates.put("email", profileEmailTV);
        updates.put("phoneNumber", profilePhoneNumTV);
        updates.put("location", profileLocationTV);
        updates.put("iban", profileIbanTV);
        if (vehiclesEditTextsLayout.getVisibility() == View.VISIBLE) {
            Log.i("TAG", "getting data from EditText Layout");
            updates.put("vehicleType", vehicleTypeET.getText().toString());
            updates.put("vehicleMake", vehicleMakeET.getText().toString());
            updates.put("vehicleModel", vehicleModelET.getText().toString());
            updates.put("vehicleYear", vehicleYearET.getText().toString());
        } else {
            Log.i("TAG", "getting data from Spinner Layout");
            updates.put("vehicleType", selectedVehicleType);
            updates.put("vehicleMake", selectedVehicleMaker);
            updates.put("vehicleModel", selectedVehicleModel);
            updates.put("vehicleYear", selectedVehicleYear);
        }
        updates.put("vehicleRegistrationNumber", profileVehicleRegNumTV);
        updates.put("vehicleLicenseURLFile", uploadedVehicleLicenseURL);
        updates.put("inspectionReportURLFile", uploadedInspectionReportURL);


        // Update the values in the database
        personalInfoRef.updateChildren(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Update was successful
                        Log.d("Update Driver", "Driver data updated successfully.");
                    } else {
                        // Update failed
                        Log.e("Update Driver", "Failed to update Driver data.", task.getException());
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
        layoutParams.copyFrom(dialog.getWindow().getAttributes());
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

    private void uploadFile(Uri fileUri, String fileType, ProgressBar progressBar, Button uploadBtn, Button viewBtn) {

        progressBar.setVisibility(View.VISIBLE);
        uploadBtn.setVisibility(View.GONE);

        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference storageRef = storage.getReference();

        // Get user details for naming the folder
        String userFolderName = profileFullNameTV.getText().toString();

        // Create a unique file name inside the user's folder
        String uniqueFileName = fileType + "_" + System.currentTimeMillis() + "_" + fileUri.getLastPathSegment();
        StorageReference fileRef = storageRef.child("DriversFiles/" + userFolderName + "/" + uniqueFileName);

        // Proceed with the file upload as before
        UploadTask uploadTask = fileRef.putFile(fileUri);
        uploadTask.addOnFailureListener(exception -> {
            Toast.makeText(getContext(), "Upload failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);
        }).addOnSuccessListener(taskSnapshot -> {
            fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String downloadUrl = uri.toString();
                if (fileType.equals("vehicle_license")) {
                    uploadedVehicleLicenseURL = downloadUrl;

                    driversDatabaseRef.child(driverUser.getUid()).child("personalInfo/vehicleLicenseURLFile").setValue(uploadedVehicleLicenseURL)
                            .addOnCompleteListener(task1 -> {
                                if (task1.isSuccessful()) {
                                    Log.d("FireBase", "added vehicle license picture successfully");
                                }
                            });

                } else if (fileType.equals("inspection_report")) {
                    uploadedInspectionReportURL = downloadUrl;

                    driversDatabaseRef.child(driverUser.getUid()).child("personalInfo/inspectionReportURLFile").setValue(uploadedInspectionReportURL)
                            .addOnCompleteListener(task1 -> {
                                if (task1.isSuccessful()) {
                                    Log.d("FireBase", "added inspection report picture successfully");
                                }
                            });
                }
                Toast.makeText(getContext(), "Upload successful", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                viewBtn.setVisibility(View.VISIBLE);
            }).addOnFailureListener(e -> {
                Toast.makeText(getContext(), "Failed to retrieve download URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                uploadBtn.setVisibility(View.VISIBLE);
            });
        });
    }

}
