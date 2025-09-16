package com.example.driver;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;
import java.util.List;

public class LocationStepsAdapter extends FragmentStateAdapter {

    private List<LocationStepsFragment> steps = new ArrayList<>();

    public LocationStepsAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return steps.get(position);
    }

    @Override
    public int getItemCount() {
        return steps.size();
    }

    @Override
    public long getItemId(int position) {
        // Return a unique ID for each fragment based on its hashcode
        return steps.get(position).hashCode();
    }

    @Override
    public boolean containsItem(long itemId) {
        for (LocationStepsFragment fragment : steps) {
            if (fragment.hashCode() == itemId) {
                return true;
            }
        }
        return false;
    }

    public void updateSteps(List<LocationStepsFragment> newSteps) {
        steps.clear();
        steps.addAll(newSteps);
        notifyDataSetChanged();
    }
}

