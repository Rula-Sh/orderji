package com.example.driver;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class SignIn extends AppCompatActivity {

    EditText emailInputET, passwordInputET;
    TextView forgotPassTV, signUpTV;
    Button signInBtn;
    FirebaseAuth mAuth; // FirebaseAuth used to handle user authentication

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null)
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            DatabaseReference database = FirebaseDatabase.getInstance().getReference();

            String userId = Objects.requireNonNull(mAuth.getCurrentUser()).getUid();
            database.child("Customers").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {

                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) { // onDataChange -> Called when data is successfully retrieved
                    if (snapshot.exists()) {
                        Log.d("AutoSignIn", "User is a customer.");
                        startActivity(new Intent(SignIn.this, CustomerHomePage.class));
                        finish();
                    } else {
                        Log.d("AutoSignIn", "User not found in Customers. Checking in Drivers.");

                        database.child("Drivers").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    Log.d("AutoSignIn", "User is a driver.");
                                    startActivity(new Intent(SignIn.this, DriverHomePage.class));
                                    finish();
                                } else {
                                    Log.d("AutoSignIn", "User not found in Drivers or Customers.");
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Log.e("AutoSignIn", "Database error in Drivers: " + error.getMessage());
                            }
                        });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) { //Called if the read operation is canceled
                    Log.e("AutoSignIn", "Database error in Customers: " + error.getMessage());
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);

        //Objects.requireNonNull(getSupportActionBar()).hide();

        // this piece of code is used to adjust the padding of a view in response to window insets, such as the system status bar,navigation bar, and other system UI elements that occupy space on the screen.
        // this ensures that the content of the view does not overlap with these system UI elements and is displayed correctly within the visible area of the screen.
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//...
//            return insets;
//      });


        emailInputET = findViewById(R.id.et_email);
        passwordInputET = findViewById(R.id.et_password);
        forgotPassTV = findViewById(R.id.tv_forgot_pass);
        signInBtn = findViewById(R.id.btn_sign_in);
        signUpTV = findViewById(R.id.tv_sign_up);
        mAuth = FirebaseAuth.getInstance(); // from this code: i have initialized an object on mAuth so i can interact with Firebase Authentication services.

        //or signIn.setOnClickListener(new View.OnClickListener() {...}
        signInBtn.setOnClickListener(v -> {
            String email = String.valueOf(emailInputET.getText());
            String password = String.valueOf(passwordInputET.getText());
            if (email.isEmpty()) {
                emailInputET.setError("This field is required");
            }
            if (password.isEmpty()) {
                passwordInputET.setError("This field is required");
            }
            if (email.equals("gp2owner@gmail.com")) { // hard coded
                startActivity(new Intent(SignIn.this, AdminActivity.class));
            } else if (!email.isEmpty() && !password.isEmpty()) {
                //startActivity(new Intent(SignIn.this, CustomerHomePage.class));
                // or new OnCompleteListener<AuthResult>()
                // Sign in user
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                            // preferred to use lambda " task1 -> {}"  rather than  "new OnCompleteListener<AuthResult>(){@Override public void onComplete(@NonNull Task<AuthResult> task) {}}"
                            if (task.isSuccessful()) {
                                // ↓ this returns the unique user ID (UID) assigned by Firebase Authentication to the current user, this UID is generated when the user is first created in Firebase Authentication
                                String userId = Objects.requireNonNull(mAuth.getCurrentUser()).getUid();
                                Log.d("SignIn", "User ID: " + userId);

                                DatabaseReference database = FirebaseDatabase.getInstance().getReference();
                                /*
                                * DatabaseReference -> represents a specific location in the Firebase Realtime Database. Using this reference, i can read, write, or update data at that specific location in the database.
                                * FirebaseDatabase ->  represents the entry point for interacting with the Firebase Realtime Database. It allows you to perform read and write operations to the database.
                                * getInstance() -> it returns a singleton instance of FirebaseDatabase, which is configured to point to my Firebase Realtime Database associated with the app's Firebase project.
                                *  A singleton is a special class that allows only one instance (or object) of itself to be created
                                * getReference() -> retrieves the root reference of your Firebase Realtime Database (meaning it points to the topmost level (or root) of my database hierarchy)
                                * */

                                database.child("Customers").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                                    /*
                                    * addListenerForSingleValueEvent -> used to fetch data once from the database. The listener is automatically removed after the data is retrieved/
                                    *                                   used to read data once and not care about real-time updates. like fetching user profile data during login or Loading configuration settings.
                                    * addValueEventListener -> used to listen for real-time updates at the specified database location.
                                    *                          use it to monitor and react to real-time updates. like displaying a live feed of data (chat messages) or Keeping UI elements in sync with database changes.
                                    * */


                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) { // onDataChange -> Called when data is successfully retrieved
                                        if (snapshot.exists()) {
                                            Log.d("SignIn", "User is a customer.");
                                            startActivity(new Intent(SignIn.this, CustomerHomePage.class));
                                        } else {
                                            Log.d("SignIn", "User not found in Customers. Checking in Drivers.");

                                            database.child("Drivers").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                                    // DataSnapshot -> It represents a snapshot of data at a specific location in the database at a particular moment in time.
                                                    //                 It is used to retrieve the data stored at a specific database reference, along with the hierarchical structure of the data.

                                                    if (snapshot.exists()) {
                                                        Log.d("SignIn", "User is a driver.");
                                                        startActivity(new Intent(SignIn.this, DriverHomePage.class));
                                                    } else {
                                                        Log.d("SignIn", "User not found in Drivers or Customers.");
                                                        Toast.makeText(SignIn.this, "Failed to retrieve user type.", Toast.LENGTH_SHORT).show();
                                                    }
                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError error) {
                                                    Log.e("SignIn", "Database error in Drivers: " + error.getMessage());
                                                    Toast.makeText(SignIn.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) { //Called if the read operation is canceled
                                        Log.e("SignIn", "Database error in Customers: " + error.getMessage());
                                        Toast.makeText(SignIn.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                            } else {
                                Toast.makeText(SignIn.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        forgotPassTV.setOnClickListener(v -> startActivity(new Intent(SignIn.this, ForgotPass.class))); //if it was a multiline code while using lambda i add curly brackets "v -> {}"

        signUpTV.setOnClickListener(v -> startActivity(new Intent(SignIn.this, CustomerSignUp.class)));

    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        finishAffinity();
//        //OR
        //finish();
    }
}