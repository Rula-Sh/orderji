package com.example.driver;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsContactUsFragment extends Fragment {


    TextView customerThoughts;
    Button sendBtn;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings_contact_us, container, false);

        customerThoughts = view.findViewById(R.id.editText_customer_thoughts);
        sendBtn = view.findViewById(R.id.btn_send_to_admin);

        sendBtn.setOnClickListener(v -> {
            if(customerThoughts.getText().toString().isEmpty()){
                Toast.makeText(requireActivity(),"Don't forget to enter what you'd like to share", Toast.LENGTH_LONG).show();
            } else {
                //save response and send it to the admin
            }
        });

        return view;
    }
}