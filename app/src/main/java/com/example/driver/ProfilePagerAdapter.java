package com.example.driver;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ProfilePagerAdapter extends FragmentStateAdapter {

    private Driver driver;

    public ProfilePagerAdapter(@NonNull FragmentActivity fragmentActivity, Driver driver) {
        super(fragmentActivity);
        this.driver = driver;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        Fragment fragment;
        switch (position) {
            case 0:
                fragment = new DriverPerformanceViewPager();
                break;
            case 1:
                fragment = new DriverDetailsViewPager();
                break;
            default:
                throw new IllegalArgumentException("Invalid position: " + position);
        }

        //Bundle -> a container used to store data as key-value pairs, used to pass data between components such as Activities, Services, or Fragments.
        Bundle args = new Bundle();
        args.putParcelable("driver", driver); // Or putSerializable
        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
