package com.example.driver;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPass extends AppCompatActivity {

    Button sendBtn;
    EditText emailET;
    ProgressBar forgotPassPB;
    FirebaseAuth mAuth;
    String emailStr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_pass);

        sendBtn = findViewById(R.id.btn_send_email);
        emailET = findViewById(R.id.et_email);
        emailStr = emailET.getText().toString();
        forgotPassPB = findViewById(R.id.forgot_pass_pb);
        mAuth = FirebaseAuth.getInstance();

        sendBtn.setOnClickListener(view -> {
            if (TextUtils.isEmpty(emailET.getText().toString())) {
                emailET.setError("This field is required");
            } else {
                if (!InputValidationUtils.isEmailValid(emailET)) {
                    emailET.setError("Email is invalid");
                    emailET.setHint("example@gmail.com");
                    //Toast.makeText(getContext(), "Input email as: taqmasha@driver.com", Toast.LENGTH_LONG).show();
                } else {
                    //validate Email by sending verification code
                    resetPassword();
                }
            }
        });
    }

    public void resetPassword() {
        forgotPassPB.setVisibility(View.VISIBLE);
        sendBtn.setVisibility(View.GONE);
        mAuth.sendPasswordResetEmail(emailStr).addOnSuccessListener(unused -> {
            Toast.makeText(ForgotPass.this, "Reset Password link has been sent to your registered Email", Toast.LENGTH_LONG).show();
            //startActivity(new Intent(getApplicationContext(), DriverHomePage.class));
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(ForgotPass.this, "Error :-" + e.getMessage(), Toast.LENGTH_LONG).show();
            forgotPassPB.setVisibility(View.GONE);
            sendBtn.setVisibility(View.VISIBLE);
        });
    }
}