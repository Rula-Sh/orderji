package com.example.driver;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

public class Settings extends AppCompatActivity {

   /* String[] settingsList = {"Notifications", "Language", "Dark Mode", "Accessibility", "Privacy & Terms", "Contact Us", "Sign Out"};
    int[] settingsIcons = {R.drawable.notification_ic, R.drawable.language_ic, R.drawable.dark_mode_ic, R.drawable.accessibility_ic, R.drawable.privacy_and_terms_ic, R.drawable.contact_us_ic, R.drawable.sign_out_ic};
    ListView listView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_settings, container, false);

       listView= view.findViewById(R.id.settings_list_view);
        XCustomBaseAdapter customBaseAdapter = new XCustomBaseAdapter(requireActivity().getApplicationContext(), settingsList, settingsIcons);
        listView.setAdapter(customBaseAdapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                Log.i("Custom_List_view","Item is clicked at position: "+ position);
            }
        });

        return view;
    }*/


    ImageView backBtn;
    TextView settingsTitle, fragmentTitle;
    ViewPager2 viewPager;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        backBtn = findViewById(R.id.back_icon);
        settingsTitle = findViewById(R.id.settings_title);
        fragmentTitle = findViewById(R.id.fragment_title);

        // viewPager
        viewPager = findViewById(R.id.settings_viewpager);
        SettingsPagerAdapter settingsPagerAdapter = new SettingsPagerAdapter(this);
        viewPager.setAdapter(settingsPagerAdapter);

        // disable swipe by setting a custom callback
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                viewPager.setUserInputEnabled(false);
                updateFragmentTitle(position);  // Update title based on selected position
            }
        });

        // Set the initial title
        updateFragmentTitle(viewPager.getCurrentItem());


        settingsTitle.setOnClickListener(view -> {
            viewPager.setCurrentItem(0, true);  // true for smooth scrolling
        });

        backBtn.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() != 0) {
                viewPager.setCurrentItem(0, true);  // true for smooth scrolling
            } else {
                onBackPressed();
            }

        });

    }

    @SuppressLint("SetTextI18n")
    private void updateFragmentTitle(int position) {
        if (position == 0) {
            fragmentTitle.setText("");
        } else if (position == 1) {
            fragmentTitle.setText("> Accessibility");
        } else if (position == 2) {
            fragmentTitle.setText("> Contact Us");
        }
    }

    @Override
    public void onBackPressed() {
        if (viewPager.getCurrentItem() > 0) {
            // If we're not on the Settings fragment, go back to it
            viewPager.setCurrentItem(0, true);  // true for smooth scrolling
        } else {
            // If we're on the Settings fragment, perform the default back action
            super.onBackPressed();  // This calls the original back behavior
        }
    }
}