package com.example.driver;

import android.app.Dialog;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;

public class AdminViewJobApplicationDetails extends AppCompatActivity {

    private JobApplication jobApplication;
    ImageView applicantPfpIV;
    String applicantPfpUrl;
    Button viewApplicantNationalIDBtn, viewApplicantDriversLicenseBtn, viewApplicantVehicleLicenseBtn, viewApplicantVehicleInsuranceBtn, viewApplicantInspectionReportBtn;
    TextView applicantFullNameTV, applicantEmailTV, applicantPhoneNumTV, applicantBirthDateTV, applicantLocationTV, applicantIbanTV, applicantYearsOfExperienceTV, applicantVehiclesDrivenTV, applicantVehicleInfoTV, applicantVehicleRegistrationNumTV;
    EditText adminResponseToApplicationET;
    Button approveApplicationBtn, declineApplicationBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_view_applicant_request);

        jobApplication = getIntent().getParcelableExtra("jobApplication");

        // Check if jobApplication is null to avoid NullPointerException
        if (jobApplication == null) {
            Toast.makeText(this, "Failed to load job application", Toast.LENGTH_SHORT).show();
            finish(); // Close the activity if there's no job application
            return;
        }

        applicantPfpIV = findViewById(R.id.applicant_profile_picture);
        applicantFullNameTV = findViewById(R.id.tv_applicant_full_name);
        applicantEmailTV = findViewById(R.id.tv_applicant_email);
        applicantPhoneNumTV = findViewById(R.id.tv_applicant_phone_number);
        applicantBirthDateTV = findViewById(R.id.tv_applicant_birth_date);
        applicantLocationTV = findViewById(R.id.tv_applicant_location);
        applicantIbanTV = findViewById(R.id.tv_applicant_iban);
        applicantYearsOfExperienceTV = findViewById(R.id.tv_applicant_years_of_experience);
        applicantVehiclesDrivenTV = findViewById(R.id.tv_applicant_types_of_vehicles_driven);
        applicantVehicleInfoTV = findViewById(R.id.tv_applicant_vehicle_info);
        applicantVehicleRegistrationNumTV = findViewById(R.id.tv_applicant_vehicle_reg_num);

        viewApplicantNationalIDBtn = findViewById(R.id.btn_view_applicant_national_id);
        viewApplicantDriversLicenseBtn = findViewById(R.id.btn_view_applicant_driver_license);
        viewApplicantVehicleLicenseBtn = findViewById(R.id.btn_view_applicant_vehicle_license);
        viewApplicantVehicleInsuranceBtn = findViewById(R.id.btn_view_applicant_vehicle_insurance);
        viewApplicantInspectionReportBtn = findViewById(R.id.btn_view_applicant_vehicle_inspection_report);

        adminResponseToApplicationET = findViewById(R.id.editText_admin_application_response);
        approveApplicationBtn = findViewById(R.id.btn_approve_application);
        declineApplicationBtn = findViewById(R.id.btn_decline_application);

        applicantPfpUrl = jobApplication.getPersonalInfo().getProfilePictureURLFile();
        Log.d("ProfilePictureURL", "URL: " + applicantPfpUrl);
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();

        Glide.get(this).getRegistry().replace(
                GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
        );

        Glide.with(this)
                .load(applicantPfpUrl)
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
                .into(applicantPfpIV);


        String fullNameStr = jobApplication.getPersonalInfo().getFirstName() + " " + jobApplication.getPersonalInfo().getLastName();
        applicantFullNameTV.setText(fullNameStr);
        applicantEmailTV.setText(jobApplication.getPersonalInfo().getEmail());
        applicantPhoneNumTV.setText(jobApplication.getPersonalInfo().getPhoneNumber());
        applicantBirthDateTV.setText(jobApplication.getPersonalInfo().getDateOfBirth());
        applicantLocationTV.setText(jobApplication.getPersonalInfo().getLocation());
        applicantIbanTV.setText(jobApplication.getPersonalInfo().getIban());
        applicantYearsOfExperienceTV.setText(jobApplication.getPersonalInfo().getYearsOfExperience());
        applicantVehiclesDrivenTV.setText(jobApplication.getPersonalInfo().getVehiclesDriven());
        applicantVehicleInfoTV.setText(jobApplication.getPersonalInfo().getVehicleInfo());
        applicantVehicleRegistrationNumTV.setText(jobApplication.getPersonalInfo().getVehicleRegistrationNumber());

        viewApplicantNationalIDBtn.setOnClickListener(view -> viewImageDialog(view, jobApplication.getPersonalInfo().getNationalIdURLFile()));

        viewApplicantDriversLicenseBtn.setOnClickListener(view -> viewImageDialog(view, jobApplication.getPersonalInfo().getDriverLicenseURLFile()));
        viewApplicantVehicleLicenseBtn.setOnClickListener(view -> viewImageDialog(view, jobApplication.getPersonalInfo().getVehicleLicenseURLFile()));
        viewApplicantVehicleInsuranceBtn.setOnClickListener(view -> viewImageDialog(view, jobApplication.getPersonalInfo().getVehicleInsuranceURLFile()));
        viewApplicantInspectionReportBtn.setOnClickListener(view -> viewImageDialog(view, jobApplication.getPersonalInfo().getInspectionReportURLFile()));

        // admin response
        approveApplicationBtn.setOnClickListener(v -> {
            if (adminResponseToApplicationET.getText().toString().isEmpty()) {
                String applicantName = jobApplication.getPersonalInfo().getFirstName();
                String response = "Dear Mr." + applicantName + " ,\n" + "\n" +
                        "Congratulations! You’ve been accepted to join our online delivery team.\n" + "\n" +
                        "An account has been created for you using the email you provided, with the temporary password \"df123.\" Please log in and change your password after signing in.\n" + "\n" +
                        "We kindly ask you to visit us tomorrow to complete some paperwork before starting your role.\n" + "\n" +
                        "We look forward to seeing you and working together!";
                Toast.makeText(AdminViewJobApplicationDetails.this, "Write down the response of the application before approving", Toast.LENGTH_LONG).show();
            } else {
                approveApplication();
            }
        });
        declineApplicationBtn.setOnClickListener(v -> {
            String applicantName = jobApplication.getPersonalInfo().getFirstName();
            String response = "Dear Mr." + applicantName + " ,\n" + "\n" +
                    "Thank you for taking the time to apply for a position on our online delivery team. After careful consideration, we regret to inform you that your application has not been approved at this time.\n" + "\n" +
                    "We truly appreciate your interest in joining us and wish you the best of luck in your future endeavors. Please feel free to reapply in the future if circumstances change.\n" + "\n" +
                    "Thank you again for your time and effort.";
            if (adminResponseToApplicationET.getText().toString().isEmpty()) {
                Toast.makeText(AdminViewJobApplicationDetails.this, "Write down the response of the application before declining", Toast.LENGTH_LONG).show();
            } else {
                declineApplication();
            }
        });
    }

    private void viewImageDialog(View v, String getUrl) {
        // Create a dialog
        Dialog dialog = new Dialog(v.getContext());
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

    private void approveApplication() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(jobApplication.getPersonalInfo().getEmail(), "def123")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = Objects.requireNonNull(task.getResult().getUser()).getUid();
                        Log.d("driver id", userId);

                        // Reference to the pending application
                        DatabaseReference pendingRef = FirebaseDatabase.getInstance()
                                .getReference("PendingJobApplications").child(jobApplication.getId());

                        // Retrieve the applicant data to move
                        pendingRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    // Get the applicant data as a Map
                                    Map<String, Object> applicantData = (Map<String, Object>) snapshot.getValue();
                                    Map<String, Object> applicantPersonalData = (Map<String, Object>) snapshot.child("personalInfo").getValue();

                                    // Check if "PerformanceInfo" exists; if not, create a default map
                                    Map<String, Object> applicantPerformanceData = new HashMap<>();
                                    if (snapshot.hasChild("performanceInfo")) {
                                        applicantPerformanceData = (Map<String, Object>) snapshot.child("performanceInfo").getValue();
                                    }

                                    // Add default performance data
                                    assert applicantPerformanceData != null;
                                    applicantPerformanceData.put("todayDeliveries", "0");
                                    applicantPerformanceData.put("todayEarnings", "0");
                                    applicantPerformanceData.put("todayHoursWorked", "0");
                                    applicantPerformanceData.put("lastWeekDeliveries", "0");
                                    applicantPerformanceData.put("lastWeekTotalEarnings", "0");
                                    applicantPerformanceData.put("lastWeekHoursWorked", "0");
                                    applicantPerformanceData.put("lastMonthDeliveries", "0");
                                    applicantPerformanceData.put("lastMonthTotalEarnings", "0");
                                    applicantPerformanceData.put("lastMonthHoursWorked", "0");
                                    applicantPerformanceData.put("ratingAverage", "0");
                                    applicantPerformanceData.put("totalNumberOfRatings", "0");
                                    applicantPerformanceData.put("totalNumberOfComments", "0");
                                    applicantPerformanceData.put("totalDeliveries", "0");
                                    applicantPerformanceData.put("acceptanceRate", "0");
                                    applicantPerformanceData.put("completionRate", "0");
                                    applicantPerformanceData.put("avgDeliveryDuration", "0");
                                    applicantPerformanceData.put("avgOnTimeDelivery", "0");
                                    Map<String, Object> reviews = new HashMap<>();
                                    applicantPerformanceData.put("reviews", reviews);

                                    // Update the status and admin comments
                                    assert applicantData != null;
                                    applicantData.put("status", "approved employee");
                                    applicantData.put("userType", "driver");
                                    applicantData.put("adminComments", adminResponseToApplicationET.getText().toString());

                                    // Add password to personal info
                                    assert applicantPersonalData != null;
                                    applicantPersonalData.put("password", "def123");

                                    // Reference to Drivers node
                                    DatabaseReference driverRef = FirebaseDatabase.getInstance().getReference("Drivers").child(userId);

                                    // Remove personalInfo from generalInfo and just set it under driver
                                    applicantData.remove("personalInfo");  // Remove personalInfo from generalInfo

                                    // Add data to Drivers
                                    driverRef.child("generalInfo").setValue(applicantData)
                                            .addOnCompleteListener(task1 -> {
                                                if (task1.isSuccessful()){
                                                    Log.d("FireBase", "added generalInfo successfully");
                                                }
                                            });
                                    driverRef.child("personalInfo").setValue(applicantPersonalData)
                                                    .addOnCompleteListener(task1 -> {
                                                       if (task1.isSuccessful()){
                                                           Log.d("FireBase", "added personalInfo successfully");
                                                       }
                                                    });
                                    driverRef.child("performanceInfo").setValue(applicantPerformanceData)
                                            .addOnCompleteListener(task1 -> {
                                                if (task1.isSuccessful()) {
                                                    Log.d("FireBase", "added performanceInfo successfully");
                                                    // Remove the applicant from PendingJobApplications
                                                    pendingRef.removeValue().addOnCompleteListener(removeTask -> {
                                                        if (removeTask.isSuccessful()) {
                                                            Toast.makeText(AdminViewJobApplicationDetails.this, "Application approved", Toast.LENGTH_SHORT).show();
                                                            finish();
                                                        } else {
                                                            Toast.makeText(AdminViewJobApplicationDetails.this, "Failed to remove from PendingJobApplications: " + Objects.requireNonNull(removeTask.getException()).getMessage(), Toast.LENGTH_LONG).show();
                                                        }
                                                    });
                                                } else {
                                                    Toast.makeText(AdminViewJobApplicationDetails.this, "Error adding to Drivers: " + Objects.requireNonNull(task1.getException()).getMessage(), Toast.LENGTH_LONG).show();
                                                }
                                            });
                                } else {
                                    Toast.makeText(AdminViewJobApplicationDetails.this, "No application found to approve.", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Toast.makeText(AdminViewJobApplicationDetails.this, "Error retrieving application data: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });

                    } else {
                        Toast.makeText(this, "Error: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }


    private void declineApplication() {
        DatabaseReference pendingRef = FirebaseDatabase.getInstance().getReference("PendingJobApplications");
        String jobApplicationId = jobApplication.getId();
        pendingRef.child(jobApplicationId).removeValue();

        StorageReference storageRef = FirebaseStorage.getInstance().getReference("jobApplicationFiles").child(jobApplicationId);
        storageRef.delete().addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Application declined", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
