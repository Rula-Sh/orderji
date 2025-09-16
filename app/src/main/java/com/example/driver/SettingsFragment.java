package com.example.driver;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;

import com.google.firebase.auth.FirebaseAuth;

import java.util.Objects;

public class SettingsFragment extends Fragment {

    SwitchCompat notification, darkMode;
    Spinner language;
    ViewPager2 viewPager;
    RelativeLayout accessibility, privacyAndTerms, contactUs, signOut;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);


        notification = view.findViewById(R.id.notification_switch);
        darkMode = view.findViewById(R.id.dark_mode_switch);
        language = view.findViewById(R.id.language_spinner);
        accessibility = view.findViewById(R.id.accessibility_item);
        privacyAndTerms = view.findViewById(R.id.privacy_and_terms_item);
        contactUs = view.findViewById(R.id.contact_us_item);
        signOut = view.findViewById(R.id.sign_out_item);

        notification.setOnClickListener(v -> {
            if (notification.isChecked()) {
                Log.d("Switch", "notification switch toggled on");
            } else {
                Log.d("Switch", "notification switch toggled off");
            }
        });

        darkMode.setOnClickListener(v -> {
            if (darkMode.isChecked()) {
                Log.d("Switch", "dark mode switch toggled on");

            } else {
                Log.d("Switch", "dark mode switch toggled off");
            }
        });

        language.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (language.getSelectedItemPosition() == 0) {
                    //change language to english if it is arabic, else do nothing
                } else {
                    //change language to arabic if it is english, else do nothing
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Get the ViewPager from the parent activity
        viewPager = requireActivity().findViewById(R.id.settings_viewpager);

        accessibility.setOnClickListener(v -> {
            // Move to AccessibilityFragment (Fragment 1)
            viewPager.setCurrentItem(1, true);  // true for smooth scrolling

        });
        //or view.findViewById(R.id.accessibility_item).setOnClickListener(vv -> {//code}); but no need since i clicked on accessibility and it is more similar to use

        privacyAndTerms.setOnClickListener(v -> {
            //go to the website of privacyAndTerms
        });

        contactUs.setOnClickListener(v -> {
            // Move to AccessibilityFragment (Fragment 1)
            viewPager.setCurrentItem(2, true);  // true for smooth scrolling
        });

        signOut.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(requireActivity(), SignIn.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            requireActivity().finish();
        });

        return view;
    }
}