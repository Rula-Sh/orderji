package com.example.driver;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class ApplyingDriverSignUp extends AppCompatActivity {

    Button nextBtn, prevBtn, submitBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_applying_driver_job_application_sign_up);

        // a ViewPager allow users to swipe between different pages of content, typically used for implementing tabs, image galleries, or walkthroughes.
        ViewPager2 viewPager = findViewById(R.id.viewpager_applying_driver_job_application);
        ApplyingDriverSignUpPagerAdapter applyingDriverSignUpPagerAdapter = new ApplyingDriverSignUpPagerAdapter(this);
        viewPager.setAdapter(applyingDriverSignUpPagerAdapter);
        // an adapter is a design pattern or a component used to bridge two incompatible interfaces or systems so they can work together. It acts as a translator, converting one interface into another that the client or system expects.
        // an adapter acts as a bridge between an AdapterView (like ViewPager2) and the underlying data for that view. The adapter is responsible for creating the views for each item in the data set and binding the data to those views.

        // disable swipe by setting a custom callback
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                viewPager.setUserInputEnabled(false);
            }
        });

        nextBtn = findViewById(R.id.btn_next);
        prevBtn = findViewById(R.id.btn_prev);
        submitBtn = findViewById(R.id.btn_submit);

        nextBtn.setOnClickListener(v -> {// 3 pages (0, 1, 2)

            int currentItem = viewPager.getCurrentItem();

            //being in page 1
            if (viewPager.getCurrentItem() == 0) {

                // Fragment -> a reusable portion of the UI and behavior in an activity. they are modular and lightweight components that can be combined to build dynamic UIs. They exist within an activity and depend on it for their lifecycle.
                Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + viewPager.getCurrentItem()); //i read that the "f" is not mandatory, but just a string tag to identify a fragment
                // getSupportFragmentManager -> This method gets the FragmentManager that is responsible for managing fragments in the activity, including adding, removing, or finding them

                if (fragment instanceof ApplyingDriverSignUpFragment1) { //called instanceof operator,checks whether an object is an instance of a specific class or a subclass of that class.
                    Log.d("ApplyingDriverSignUp", "in fragment 1");
                    ApplyingDriverSignUpFragment1 signUpFragment1 = (ApplyingDriverSignUpFragment1) fragment;

                    if (signUpFragment1.validateInputs()) {
                        Log.d("ApplyingDriverSignUp", "validate fragment 1 true");
                        HashMap<String, String> applyingDriverInputData1 = signUpFragment1.getInputData();
                        Log.d("ApplyingDriverSignUp - fragment1 data", String.valueOf(applyingDriverInputData1));
                        viewPager.setCurrentItem(currentItem + 1);
                        // view prevBtn when i reach the second page
                        prevBtn.setVisibility(View.VISIBLE);
                    } else {
                        Log.d("ApplyingDriverSignUp", "validate fragment 1 false");
                    }
                }
            }

            //being in page 2
            else if (viewPager.getCurrentItem() == 1) {

                Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + viewPager.getCurrentItem());

                if (fragment instanceof ApplyingDriverSignUpFragment2) {
                    Log.d("ApplyingDriverSignUp", "fragment 2");
                    ApplyingDriverSignUpFragment2 signUpFragment2 = (ApplyingDriverSignUpFragment2) fragment;

                    if (signUpFragment2.validateInputs()) {
                        Log.d("ApplyingDriverSignUp", "validate fragment 2 true");
                        HashMap<String, String> applyingDriverInputData2 = signUpFragment2.getInputData();
                        Log.d("ApplyingDriverSignUp - fragment2 data", String.valueOf(applyingDriverInputData2));
                        viewPager.setCurrentItem(currentItem + 1);
                        nextBtn.setVisibility(View.GONE);
                        submitBtn.setVisibility(View.VISIBLE);
                    } else {
                        Log.d("ApplyingDriverSignUp", "validate fragment 2 false");
                    }

                }
            }
        });
        // prevBtn
        prevBtn.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() > 0) { // 4 pages (0, 1, 2, 3)
                viewPager.setCurrentItem(viewPager.getCurrentItem() - 1);
                // remove prevBtn when i reach the first page
                if (viewPager.getCurrentItem() == 0) {
                    prevBtn.setVisibility(View.GONE);
                }
                // view nextBtn when i reach the last page -1
                if (viewPager.getCurrentItem() < 2) {
                    nextBtn.setVisibility(View.VISIBLE);
                    submitBtn.setVisibility(View.GONE);
                }
            }
        });

        submitBtn.setOnClickListener(v -> {

            //being in page 4 (the next button will not be there, so this code is moved to the Submit button)
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + viewPager.getCurrentItem());

            //being in page 3
                if (fragment instanceof ApplyingDriverSignUpFragment3) {
                    Log.d("ApplyingDriverSignUp", "fragment 3");
                    ApplyingDriverSignUpFragment3 applyingDriverSignUpFragment3 = (ApplyingDriverSignUpFragment3) fragment;

                    if (applyingDriverSignUpFragment3.validateInputs()) {
                        Log.d("ApplyingDriverSignUp", "validate fragment 3 true");
                        HashMap<String, String> applyingDriverInputData3 = applyingDriverSignUpFragment3.getInputData();
                        Log.d("ApplyingDriverSignUp - fragment3 data", String.valueOf(applyingDriverInputData3));

                        //save all ApplyingDriverSignUp data
                        HashMap<String, String> fullSignUpData = new HashMap<>();

                        //get data from each fragment
                        Fragment fragment1 = getSupportFragmentManager().findFragmentByTag("f0");
                        if (fragment1 instanceof ApplyingDriverSignUpFragment1) {
                            fullSignUpData.putAll(((ApplyingDriverSignUpFragment1) fragment1).getInputData());
                        }

                        Fragment fragment2 = getSupportFragmentManager().findFragmentByTag("f1");
                        if (fragment2 instanceof ApplyingDriverSignUpFragment2) {
                            fullSignUpData.putAll(((ApplyingDriverSignUpFragment2) fragment2).getInputData());
                        }

                        Fragment fragment3 = getSupportFragmentManager().findFragmentByTag("f2");
                        if (fragment3 instanceof ApplyingDriverSignUpFragment3) {
                            fullSignUpData.putAll(((ApplyingDriverSignUpFragment3) fragment3).getInputData());
                        }

                        //submit to Firebase
                        createPendingJobApplicationsOnFireBase(fullSignUpData);

                        startActivity(new Intent(ApplyingDriverSignUp.this, DriverSubmitSignUp.class));

                    } else {
                        Log.d("ApplyingDriverSignUp", "validate fragment 3 false");
                    }
                }
        });
    }
    public void createPendingJobApplicationsOnFireBase(HashMap<String, String> personalInfo) {
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://driver1-da2e7-default-rtdb.asia-southeast1.firebasedatabase.app");
        DatabaseReference pendingRequestsRef = database.getReference("PendingJobApplications");

        // Get a unique ID for the request
        String requestId = pendingRequestsRef.push().getKey();
        Log.d("RequestId", "Generated Request ID: " + requestId);

        if (requestId != null) {
            // Create a map to hold the full data (personalInfo, status, adminComments)
            Map<String, Object> requestMap = new HashMap<>();

            // Add personal information under "personalInfo" node
            requestMap.put("personalInfo", personalInfo);
            requestMap.put("status", "pending");
            requestMap.put("adminComments", "");
            Log.d("PersonalInfo", "Personal Info: " + personalInfo.toString());

            // Save the request data to Firebase
            pendingRequestsRef.child(requestId).setValue(requestMap)
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "User data saved successfully"))
                    .addOnFailureListener(e -> Log.e("Firebase", "Error saving user data", e));
        }
    }
}

