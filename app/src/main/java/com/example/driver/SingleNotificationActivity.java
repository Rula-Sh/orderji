package com.example.driver;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SingleNotificationActivity extends AppCompatActivity {

    TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_notification);

        textView = findViewById(R.id.notification_text);
        String data = getIntent().getStringExtra("description");
        textView.setText(data);

    }
}