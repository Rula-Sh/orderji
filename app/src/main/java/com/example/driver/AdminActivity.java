package com.example.driver;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import android.content.Intent;

public class AdminActivity extends AppCompatActivity {

    private List<JobApplication> jobApplications;
    private AdminJobApplicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        RecyclerView jobApplicationRecyclerView = findViewById(R.id.recycler_view_job_application_requests);
        jobApplications = new ArrayList<>();

        adapter = new AdminJobApplicationAdapter(this, jobApplications, jobApplication -> {
            Intent intent = new Intent(this, AdminViewJobApplicationDetails.class);
            intent.putExtra("jobApplication", jobApplication);
            startActivity(intent);
        });
        jobApplicationRecyclerView.setAdapter(adapter);
        jobApplicationRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadJobApplications();
    }

    private void loadJobApplications() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("PendingJobApplications");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                jobApplications.clear(); // Clear existing applications to avoid duplication
                for (DataSnapshot data : snapshot.getChildren()) {
                    JobApplication jobApplication = data.getValue(JobApplication.class);
                    if (jobApplication != null) {
                        jobApplication.setId(data.getKey());
                        jobApplications.add(jobApplication);
                    }
                }
                adapter.notifyDataSetChanged(); // Notify the adapter that the data has changed
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("AdminActivity", "Failed to read job applications", error.toException());
            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        //loadJobApplications(); // Reload job applications when the activity is resumed
    }
}

