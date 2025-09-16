package com.example.driver;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.os.Bundle;
import android.widget.ExpandableListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class SettingsAccessibilityFragment extends Fragment {

    List<String> listGroup;
    HashMap<String, List<String>> listChild;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_settings_accessibility, container, false);

        // Initialize the data
        initData();

        // Set up ExpandableListView
        ExpandableListView expandableListView = view.findViewById(R.id.expandableListView);
        CustomExpandableListAdapter adapter = new CustomExpandableListAdapter(requireActivity(), listGroup, listChild);
        expandableListView.setAdapter(adapter);

        expandableListView.setGroupIndicator(null); // Remove default indicator

        return view;
    }

    // Initialize listGroup and listChild data
    private void initData() {
        listGroup = new ArrayList<>();
        listChild = new HashMap<>();

        // Add a group (e.g., Text Size Adjustment)
        listGroup.add("Text Size Adjustment");

        // Create child list for this group (can be empty if you're not adding more children)
        List<String> childList = new ArrayList<>();
        childList.add(""); // No children for now (if using a custom layout like SeekBar, this can be empty)

        // Map the group to its child list
        listChild.put(listGroup.get(0), childList);
    }
}
