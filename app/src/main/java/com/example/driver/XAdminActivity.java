/*
package com.example.driver;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XAdminActivity extends AppCompatActivity {


    private RecyclerView recyclerView;
    private AdminJobApplicationAdapter adapter;
    private List<JobApplication> jobApplications;
    private DatabaseReference pendingRequestsRef;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        recyclerView = findViewById(R.id.recycler_view_job_application_requests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        jobApplications = new ArrayList<>();
        adapter = new AdminJobApplicationAdapter(this, jobApplications, this::showApplicationDialog);
        recyclerView.setAdapter(adapter);

        pendingRequestsRef = FirebaseDatabase.getInstance().getReference("PendingjobApplicationRequests");

        // Fetch job applications from Firebase
        pendingRequestsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                jobApplications.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    JobApplication jobApplication = snapshot.getValue(JobApplication.class);
                    if (jobApplication != null) {
                        jobApplications.add(jobApplication);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Failed to fetch job applications", databaseError.toException());
            }
        });

        // Fetch data from Firebase and display in RecyclerView
        //fetchJobApplications();

        mAuth = FirebaseAuth.getInstance();

        //move this code where when the PendingJobApplication of the driver is approved
//        String email = "", password = "";
//        mAuth.createUserWithEmailAndPassword(email, password)
//                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
//                    @Override
//                    public void onComplete(@NonNull Task<AuthResult> task) {
//                        if (task.isSuccessful()) {
//                            // Sign in success, update UI with the signed-in user's information
//                            //FirebaseUser user = mAuth.getCurrentUser();
//
//                            Toast.makeText(AdminActivity.this, "Account Created.",
//                                    Toast.LENGTH_SHORT).show();
//                        } else {
//                            // If sign in fails, display a message to the user.
//                            Toast.makeText(AdminActivity.this, "Failed to create account.",
//                                    Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                });
    }

    private void showApplicationDialog(JobApplication jobApplication) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.admin_dialog_application_details);

        TextView requestIdTextView = dialog.findViewById(R.id.applicant_request_id);
        TextView nameTextView = dialog.findViewById(R.id.applicant_name);
        TextView emailTextView = dialog.findViewById(R.id.applicant_email);
        TextView phoneTextView = dialog.findViewById(R.id.applicant_phone_num);
        TextView birthDateTextView = dialog.findViewById(R.id.applicant_birth_date);
        TextView locationTextView = dialog.findViewById(R.id.applicant_location);
        TextView experienceTextView = dialog.findViewById(R.id.applicant_years_of_experience);
        TextView vehiclesTextView = dialog.findViewById(R.id.applicant_vehicles_driven);
        TextView vehicleRegTextView = dialog.findViewById(R.id.applicant_vehicle_registration_number);
        TextView vehicleInfoTextView = dialog.findViewById(R.id.applicant_vehicle_info);
        TextView ibanTextView = dialog.findViewById(R.id.applicant_iban);
        EditText adminReplyEditText = dialog.findViewById(R.id.admin_reply);
        Button approveButton = dialog.findViewById(R.id.approve_button);
        Button declineButton = dialog.findViewById(R.id.decline_button);

        requestIdTextView.setText(jobApplication.getRequestId());
        nameTextView.setText(jobApplication.getFirstName() + " " + jobApplication.getLastName());
        emailTextView.setText(jobApplication.getEmail());
        phoneTextView.setText(jobApplication.getPhoneNum());
        birthDateTextView.setText(jobApplication.getBirthDate());
        locationTextView.setText(jobApplication.getLocation());
        experienceTextView.setText(jobApplication.getYearsOfExperience());
        vehiclesTextView.setText(jobApplication.getVehiclesDriven());
        vehicleRegTextView.setText(jobApplication.getVehicleRegistrationNumber());
        vehicleInfoTextView.setText(jobApplication.getVehicleType() + " " + jobApplication.getVehicleMaker() + " " + jobApplication.getVehicleModel() + " (" + jobApplication.getVehicleYear() + ")");
        ibanTextView.setText(jobApplication.getIban());

        approveButton.setOnClickListener(v -> {
            String adminReply = adminReplyEditText.getText().toString().trim();
            if (TextUtils.isEmpty(adminReply)) {
                Toast.makeText(this, "Please add a reply", Toast.LENGTH_SHORT).show();
            } else {
                approveJobApplication(jobApplication, adminReply);
                dialog.dismiss();
            }
        });

        declineButton.setOnClickListener(v -> {
            String adminReply = adminReplyEditText.getText().toString().trim();
            if (TextUtils.isEmpty(adminReply)) {
                Toast.makeText(this, "Please add a reply", Toast.LENGTH_SHORT).show();
            } else {
                declineJobApplication(jobApplication, adminReply);
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void approveJobApplication(JobApplication jobApplication, String adminReply) {
        // Move to Driver node
        DatabaseReference driverRef = FirebaseDatabase.getInstance().getReference("Drivers").child(jobApplication.getRequestId());
        driverRef.setValue(jobApplication).addOnSuccessListener(aVoid -> {
            // Generate new ID and password for the driver, send email with the reply and new credentials
            pendingRequestsRef.child(jobApplication.getRequestId()).removeValue();
            // Implement email sending logic here with adminReply and credentials
            Toast.makeText(this, "Job application approved", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to approve job application", Toast.LENGTH_SHORT).show();
        });
    }
    //when approving the job application this code must be used: to move the driver files from the jobApplicationFiles folder to driverFiles Folder
    private void moveFilesToUserIdFolder(String oldFolderName, String userId) {
        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference storageRef = storage.getReference();

        // Define old and new paths
        StorageReference oldNationalIdRef = storageRef.child("uploads/" + oldFolderName + "/National_ID.jpg");
        StorageReference oldProfilePictureRef = storageRef.child("uploads/" + oldFolderName + "/Profile_Picture.jpg");

        StorageReference newNationalIdRef = storageRef.child("uploads/" + userId + "/National_ID.jpg");
        StorageReference newProfilePictureRef = storageRef.child("uploads/" + userId + "/Profile_Picture.jpg");

        // Copy each file to the new location
        oldNationalIdRef.getBytes(Long.MAX_VALUE).addOnSuccessListener(bytes -> {
            newNationalIdRef.putBytes(bytes).addOnSuccessListener(taskSnapshot -> {
                // Optionally delete the old file after copying
                oldNationalIdRef.delete();
            });
        });

        oldProfilePictureRef.getBytes(Long.MAX_VALUE).addOnSuccessListener(bytes -> {
            newProfilePictureRef.putBytes(bytes).addOnSuccessListener(taskSnapshot -> {
                // Optionally delete the old file after copying
                oldProfilePictureRef.delete();
            });
        });
    }

    private void declineJobApplication(JobApplication jobApplication, String adminReply) {
        // Send decline email with admin reply
        pendingRequestsRef.child(jobApplication.getRequestId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    // Implement email sending logic here with adminReply
                    Toast.makeText(this, "Job application declined", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to decline job application", Toast.LENGTH_SHORT).show();
                });
    }

    */
/*public void fetchJobApplications() {
        pendingRequestsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<JobApplication> jobApplicationList = new ArrayList<>();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    JobApplication application = dataSnapshot.getValue(JobApplication.class);
                    jobApplicationList.add(application);
                }
                adapter = new AdminJobApplicationAdapter(jobApplicationList, AdminActivity.this);
                recyclerView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error retrieving job applications", error.toException());
            }
        });
    }*//*


    public void updateApplicationStatus(String requestId, String newStatus, String adminComments) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference requestRef = database.getReference("pendingRequests").child(requestId);

        // Update the status and adminComments
        Map<String, Object> updateMap = new HashMap<>();
        updateMap.put("status", newStatus);
        updateMap.put("adminComments", adminComments);

        // Update the status and comments in Firebase
        requestRef.updateChildren(updateMap)
                .addOnSuccessListener(aVoid -> {
                    // Update successful
                    Log.d("Firebase", "Status and comments updated successfully");
                })
                .addOnFailureListener(e -> {
                    // Handle failure
                    Log.e("Firebase", "Error updating status and comments", e);
                });
    }

}
*/
