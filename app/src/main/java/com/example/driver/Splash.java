package com.example.driver;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

public class Splash extends AppCompatActivity {

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        FirebaseApp.initializeApp(this);

        mAuth=FirebaseAuth.getInstance();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

//                if(mAuth.getCurrentUser() != null){
//                    startActivity(new Intent(Splash.this, DriverHomePage.class));
//                } else {
                    startActivity(new Intent(Splash.this, SignIn.class));
//                }
                finish();
            }
        }, 1000);

//        Button b= findViewById(R.id.buttonG);
//        //b.setOnClickListener(new View.OnClickListener() {@Override public void onClick(View v) { //code } });
//        b.setOnClickListener(v -> startActivity(new Intent(Splash.this, SignIn.class)));
    }
}