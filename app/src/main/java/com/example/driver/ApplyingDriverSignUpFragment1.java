package com.example.driver;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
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
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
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
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.OkHttpClient;

public class ApplyingDriverSignUpFragment1 extends Fragment {

    /*
    Valid IBAN
    JO15AAAA1234567890123456789012
    JO71CBJO0000000000001234567890
    DE89370400440532013000

    Invalid IBAN
    JO15AAAA12345678901234567890   // 29 characters.
    JO15AAA12345678901234567890123 //("AAA") is missing one character. Jordanian bank identifiers must have 4 characters.
    DE89AAA400440532013000         // only numeric values or valid alphanumeric bank identifiers. "AAA" is not a valid bank identifier in Germany
 */
    EditText applyingDriverFirstNameET, applyingDriverLastNameET, applyingDriverEmailET, applyingDriverPhoneNumberET, applyingDriverBirthdateET, applyingDriverLocationET, applyingDriverIbanET;
    Button uploadApplyingDriverNationalIdBtn, uploadApplyingDriverPfpBtn;
    Button viewApplyingDriverNationalIdBtn, viewApplyingDriverPfpBtn;
    String uploadedApplyingDriverNationalIdURL = "", uploadedApplyingDriverPfpURL = "";
    ProgressBar uploadApplyingDriverNationalIdPB, uploadApplyingDriverProfilePicturePB;
    boolean isApplyingDriverFirstNameValid, isApplyingDriverLastNameValid, isApplyingDriverPhoneNumValid, isApplyingDriverBirthDateValid, isApplyingDriverLocationValid;
    boolean isUploadingApplyingDriverNationalId;
    // ActivityResultLauncher is a class that is part of Activity Result API launcher for handling a specific intent
    private ActivityResultLauncher<Intent> filePickerLauncher;


    @SuppressLint("ClickableViewAccessibility")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // inflate the layout for this fragment //***********************
        // inflate() ->reads an XML layout file and creates the actual View hierarchy in memory
        View view1 = inflater.inflate(R.layout.applying_driver_sign_up_viewpager_item1, container, false);
        Log.v("TAG", "ApplyingDriverSignUpFragment1 - fragment 1");

        applyingDriverFirstNameET = view1.findViewById(R.id.et_applying_driver_first_name);
        applyingDriverLastNameET = view1.findViewById(R.id.et_applying_driver_last_name);
        applyingDriverEmailET = view1.findViewById(R.id.et_applying_driver_email);
        applyingDriverPhoneNumberET = view1.findViewById(R.id.et_applying_driver_phone_num);
        applyingDriverBirthdateET = view1.findViewById(R.id.et_applying_driver_date_of_birth);
        applyingDriverLocationET = view1.findViewById(R.id.et_applying_driver_location);
        applyingDriverIbanET = view1.findViewById(R.id.et_applying_driver_iban);
        uploadApplyingDriverNationalIdBtn = view1.findViewById(R.id.btn_upload_applying_driver_id);
        viewApplyingDriverNationalIdBtn = view1.findViewById(R.id.btn_view_applying_driver_id);
        uploadApplyingDriverPfpBtn = view1.findViewById(R.id.btn_upload_applying_driver_pfp);
        viewApplyingDriverPfpBtn = view1.findViewById(R.id.btn_view_applying_driver_pfp);
        uploadApplyingDriverNationalIdPB = view1.findViewById(R.id.progress_bar_upload_applying_driver_national_id);
        uploadApplyingDriverProfilePicturePB = view1.findViewById(R.id.progress_bar_upload_applying_driver_profile_picutre);
        //ibanET.setTransformationMethod(new PasswordTransformationMethod());

        // Initialize the file picker launcher
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> { // the result of the file selection will be processed here
                    if (result.getResultCode() == Activity.RESULT_OK) { // if the user successfully selected a file
                        Intent data = result.getData();
                        // Intent ->  is a messaging object used to request an action from another component of the app, such as starting an activity, sending data between components, or interacting with services.
                        if (data != null && data.getData() != null) {
                            Uri fileUri = data.getData(); // URI : Uniform Resource Identifier
                            // Call uploadFile method
                            if (isUploadingApplyingDriverNationalId) {
                                uploadFile(fileUri, "National_ID", uploadApplyingDriverNationalIdPB, uploadApplyingDriverNationalIdBtn, viewApplyingDriverNationalIdBtn);
                            } else {
                                uploadFile(fileUri, "Profile_Picture", uploadApplyingDriverProfilePicturePB, uploadApplyingDriverPfpBtn, viewApplyingDriverPfpBtn);
                            }
                        }
                    }
                }
        );

        String regexName = "^[a-zA-Zء-ي']{1,10} ?[a-zA-Zء-ي']{0,10}$"; // should be the same "^[a-zA-Zء-ي']{1,10} ?[a-zA-Zء-ي']{0,10}$"
        Pattern pattern = Pattern.compile(regexName);

        applyingDriverFirstNameET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                String firstNameInputText = applyingDriverFirstNameET.getText().toString();
                if (!firstNameInputText.isEmpty()) {
                    Matcher matcher = pattern.matcher(firstNameInputText);
                    if (matcher.matches()) {
                        isApplyingDriverFirstNameValid = true;
                    } else {
                        isApplyingDriverFirstNameValid = false;
                        applyingDriverFirstNameET.setError("Invalid input");
                    }
                } else {
                    isApplyingDriverFirstNameValid = false;
                    applyingDriverFirstNameET.setError("This field is required");
                }
            }
        });

        applyingDriverLastNameET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                if (!applyingDriverLastNameET.getText().toString().isEmpty()) {
                    String inputText = applyingDriverLastNameET.getText().toString();
                    Matcher matcher = pattern.matcher(inputText);
                    if (matcher.matches()) {
                        isApplyingDriverLastNameValid = true;
                    } else {
                        isApplyingDriverLastNameValid = false;
                        applyingDriverLastNameET.setError("Invalid input");
                    }
                } else {
                    isApplyingDriverLastNameValid = false;
                    applyingDriverLastNameET.setError("This field is required");
                }
            }
        });

        applyingDriverEmailET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                if (TextUtils.isEmpty(applyingDriverEmailET.getText().toString())) {
                    applyingDriverEmailET.setError("This field is required");
                } else {
                    if (!InputValidationUtils.isEmailValid(applyingDriverEmailET)) {
                        applyingDriverEmailET.setError("Email is invalid");
                        applyingDriverEmailET.setHint("example@gmail.com");
                        //Toast.makeText(getContext(), "Input email as: taqmasha@driver.com", Toast.LENGTH_LONG).show();
                    } //else {validate Email by sending verification code}
                }
            }
        });

        applyingDriverPhoneNumberET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                if (TextUtils.isEmpty(applyingDriverPhoneNumberET.getText().toString())) {
                    isApplyingDriverPhoneNumValid = false;
                    applyingDriverPhoneNumberET.setError("This field is required");
                } else {
                    if (applyingDriverPhoneNumberET.getText().toString().length() != 10) {
                        isApplyingDriverPhoneNumValid = false;
                        applyingDriverPhoneNumberET.setError("Phone number must be 10 digits");
                    } else {
                        isApplyingDriverPhoneNumValid = true;
                    }
                }
            }
        });

        Calendar calendar = Calendar.getInstance();
        DatePickerDialog.OnDateSetListener datePicker = getOnDateSetListener(calendar);

        applyingDriverBirthdateET.setOnClickListener(v ->
                new DatePickerDialog(requireContext(), datePicker,
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)).show());

        // Set onTouchListener to handle the click event on the drawable
        applyingDriverLocationET.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (applyingDriverLocationET.getCompoundDrawables()[2] != null && // this checks of the help icon exists , 2 represents where the icon is
                        event.getRawX() >= (applyingDriverLocationET.getRight() - applyingDriverLocationET.getCompoundDrawables()[2].getBounds().width())) { // this check if the user clicked in the icon
                    if (applyingDriverLocationET.getError() == null) {
                        // Show the dialog if there's no error // used to show the dialog for the first time?
                        InputValidationUtils.showStepsDialog(requireContext(), requireActivity());
                    }
                    // Clear the error to prevent the error icon from showing
                    applyingDriverLocationET.setError(null);
                    return true;
                }
            }
            return false;
        });

        applyingDriverLocationET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                String url = applyingDriverLocationET.getText().toString();
                if (url.isEmpty()) {
                    applyingDriverLocationET.setError("This field is required");
                    isApplyingDriverLocationValid = false;
                } else {
                    if (!InputValidationUtils.isValidGoogleMapsUrl(url)) {
                        applyingDriverLocationET.setError("Invalid URL. Please enter a valid Google Maps link.");
                        isApplyingDriverLocationValid = false;
                    } else {
                        isApplyingDriverLocationValid = true;
                    }
                }
            }
        });

        applyingDriverIbanET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                if (TextUtils.isEmpty(applyingDriverIbanET.getText().toString())) {
                    applyingDriverIbanET.setError("This field is required");
                }
            }
        });

        uploadApplyingDriverNationalIdBtn.setOnClickListener(v -> {
            if (isApplyingDriverFirstNameValid && isApplyingDriverLastNameValid) {
                isUploadingApplyingDriverNationalId = true;
                openFilePicker();
            } else {
                Toast.makeText(requireContext(), "Input your first and last name before uploading your national id", Toast.LENGTH_SHORT).show();
            }
        });
        viewApplyingDriverNationalIdBtn.setOnClickListener(view -> viewImageDialog(requireContext(), uploadedApplyingDriverNationalIdURL));

        uploadApplyingDriverPfpBtn.setOnClickListener(v -> {
            if (isApplyingDriverFirstNameValid && isApplyingDriverLastNameValid) {
                isUploadingApplyingDriverNationalId = false;
                openFilePicker();
            } else {
                Toast.makeText(requireContext(), "Input your first and last name before uploading your profile picture", Toast.LENGTH_SHORT).show();
            }
        });
        viewApplyingDriverPfpBtn.setOnClickListener(view -> viewImageDialog(requireContext(), uploadedApplyingDriverPfpURL));

        return view1;
        // was this code without anything else in method nor class
        // return inflater.inflate(R.layout.sign_up_viewpager_item1, container, false);

    }

    private DatePickerDialog.OnDateSetListener getOnDateSetListener(Calendar calendar) {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat fmtDate = new SimpleDateFormat("dd / MM / yyyy");
        return (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            String selectedDate = fmtDate.format(calendar.getTime());
            applyingDriverBirthdateET.setText(selectedDate);
            applyingDriverBirthdateET.setError(null);

            if (isAbove18(calendar)) {
                applyingDriverBirthdateET.setError(null);
                isApplyingDriverBirthDateValid = true;
            } else {
                applyingDriverBirthdateET.setError("You must be at least 18 years old.");
                Toast.makeText(requireContext(), "You must be at least 18 years old.", Toast.LENGTH_SHORT).show();
            }
        };
    }

    private boolean isAbove18(Calendar selectedDate) {
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - selectedDate.get(Calendar.YEAR);

        // Check if the user hasn't had their birthday this year
        if (today.get(Calendar.MONTH) < selectedDate.get(Calendar.MONTH) ||
                (today.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH) &&
                        today.get(Calendar.DAY_OF_MONTH) < selectedDate.get(Calendar.DAY_OF_MONTH))) {
            age--;
        }
        return age >= 18;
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

        // Get user details to name the folder
        String firstName = applyingDriverFirstNameET.getText().toString();
        String lastName = applyingDriverLastNameET.getText().toString();
        String userFolderName = firstName + "_" + lastName;

        // Create a unique file name inside the user's folder
        String uniqueFileName = fileType + "_" + System.currentTimeMillis() + "_" + fileUri.getLastPathSegment();
        StorageReference fileRef = storageRef.child("jobApplicationsFiles/" + userFolderName + "/" + uniqueFileName);

        UploadTask uploadTask = fileRef.putFile(fileUri);
        uploadTask.addOnFailureListener(exception -> {
            Toast.makeText(getContext(), "Upload failed, please try again", Toast.LENGTH_SHORT).show();
            Log.e("Upload failed:" , Objects.requireNonNull(exception.getMessage()));
            progressBar.setVisibility(View.GONE);
            uploadBtn.setVisibility(View.VISIBLE);
        }).addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
            String downloadUrl = uri.toString();
            if (fileType.equals("National_ID")) {
                uploadedApplyingDriverNationalIdURL = downloadUrl;
            } else if (fileType.equals("Profile_Picture")) {
                uploadedApplyingDriverPfpURL = downloadUrl;
            }
            Toast.makeText(getContext(), "Upload successful", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            viewBtn.setVisibility(View.VISIBLE);
        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Failed to retrieve file, please try again", Toast.LENGTH_SHORT).show();
            Log.e("Failed to retrieve download URL:" , Objects.requireNonNull(e.getMessage()));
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

        //Glide -> an open-source image loading and caching library for Android, designed to simplify the process of fetching, displaying, and managing images and other media in Android apps. It is efficient and optimized for smooth scrolling in apps, such as galleries or lists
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

    public boolean validateInputs() {
        Log.i("TAG", "validating fields");
        //this if statement is used to name the uploaded files in fragment 3 with the user full name
        if (isApplyingDriverFirstNameValid && isApplyingDriverLastNameValid) {
            saveFullName();
        }
        if (uploadedApplyingDriverNationalIdURL.isEmpty()) {
            Toast.makeText(getContext(), "Upload a your national ID first", Toast.LENGTH_SHORT).show();
            return false;
        } else if (uploadedApplyingDriverPfpURL.isEmpty()) {
            Toast.makeText(getContext(), "Upload a your profile picture first", Toast.LENGTH_SHORT).show();
            return false;
        } else {
            return validateEditTextFieldsIfItIsNotEmpty(applyingDriverFirstNameET, applyingDriverLastNameET, applyingDriverEmailET, applyingDriverPhoneNumberET, applyingDriverBirthdateET, applyingDriverLocationET, applyingDriverIbanET) && InputValidationUtils.isEmailValid(applyingDriverEmailET) && InputValidationUtils.isIbanValid(applyingDriverIbanET);
        }
//        return true;
    }

    // getting data input to save in the database
    public HashMap<String, String> getInputData() {
        Log.i("TAG", "getting data");

        HashMap<String, String> data = new HashMap<>();
        data.put("firstName", applyingDriverFirstNameET.getText().toString());
        data.put("lastName", applyingDriverLastNameET.getText().toString());
        data.put("email", applyingDriverEmailET.getText().toString());
        data.put("phoneNumber", applyingDriverPhoneNumberET.getText().toString());
        data.put("dateOfBirth", applyingDriverBirthdateET.getText().toString());
        data.put("location", applyingDriverLocationET.getText().toString());
        data.put("iban", applyingDriverIbanET.getText().toString());
        data.put("nationalIdURLFile", uploadedApplyingDriverNationalIdURL);
        data.put("profilePictureURLFile", uploadedApplyingDriverPfpURL);

        return data;
    }

    // check if the EditText is empty
    boolean validateEditTextFieldsIfItIsNotEmpty(@NonNull EditText... fields) {
        Log.i("TAG", "checking if data is not empty");
        boolean isValid = true;

        for (EditText field : fields) { //  enhanced for loop or for-each loop
            field.clearFocus();
            if (field.getText().toString().trim().isEmpty()) {
                field.setError("Please fill in the field");
                isValid = false;
            }
        }
        return isValid;
    }

    public void saveFullName() {
        String firstName = applyingDriverFirstNameET.getText().toString();
        String lastName = applyingDriverLastNameET.getText().toString();
        String fullName = firstName + "_" + lastName;

        // Save to SharedPreferences
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("UserFullName", Context.MODE_PRIVATE); // getSharedPreferences opens or creates a shared preferences file named "UserFullName" for storing data. Context.MODE_PRIVATE ensures that the data is only accessible in the application.
        SharedPreferences.Editor editor = sharedPreferences.edit(); // edit() opens the shared preferences for editing
        editor.putString("fullName", fullName); // add a key-value pair to the shared preferences
        editor.apply(); // Save changes
    }


// for InputValidationUtils.java.... i realized that this code causes to move to the next fragment while there is an error on the EditText... Need to solve the problem or delete

/*

        emailEditText.setOnFocusChangeListener((v, b) -> {
            InputValidationUtils.validateEmail(emailEditText, b);
        });

        phoneNumberEditText.setOnFocusChangeListener((v, b) -> {
            InputValidationUtils.validateEmail(phoneNumberEditText, b);
        });

        // Set onTouchListener to handle the click event on the drawable
        locationEditText.setOnTouchListener((v, event) -> {
            InputValidationUtils.validateLocationOnT(locationEditText, event, requireContext(), requireActivity());
            return false; // Return false to allow other touch events to be processed

        });

        locationEditText.setOnFocusChangeListener((v, b) -> {
            InputValidationUtils.validateLocation(locationEditText, b);
        });

        ibanEditText.setOnFocusChangeListener((v, b) -> {
                InputValidationUtils.validateIban(ibanEditText, b);
            });

//-----

    public boolean validateInputs() {
        Log.i("TAG", "validating fields");
        return InputValidationUtils.validateEditTextFieldsIfItIsNotEmpty(firstNameEditText, lastNameEditText, emailEditText, phoneNumberEditText, birthdateEditText, locationEditText, ibanEditText);

    }

    // getting data input to save in the database
    public String[] getInputData() {
        Log.i("TAG", "getting data");
        return InputValidationUtils.getInputDataFromEditTexts(firstNameEditText, lastNameEditText, emailEditText, phoneNumberEditText, birthdateEditText, locationEditText, ibanEditText);
    }

 */
}
