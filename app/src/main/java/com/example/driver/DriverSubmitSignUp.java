package com.example.driver;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class DriverSubmitSignUp extends AppCompatActivity {

    Button backToSignInPageBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_driver_submit_sign_up);

        backToSignInPageBtn = findViewById(R.id.btn_back_to_sign_in_page);

        backToSignInPageBtn.setOnClickListener(view -> {
            startActivity(new Intent(DriverSubmitSignUp.this, SignIn.class));
        });
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        startActivity(new Intent(DriverSubmitSignUp.this, SignIn.class));
    }
}