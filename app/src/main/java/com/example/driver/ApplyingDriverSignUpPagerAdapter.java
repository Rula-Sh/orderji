package com.example.driver;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ApplyingDriverSignUpPagerAdapter extends FragmentStateAdapter {

    public ApplyingDriverSignUpPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new ApplyingDriverSignUpFragment1(); // page 1
            case 1:
                return new ApplyingDriverSignUpFragment2(); // page 2
            case 2:
                return new ApplyingDriverSignUpFragment3(); // page 3
            default:
                throw new IllegalArgumentException("Invalid position: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return 3; // Number of pages in ViewPager
    }

}


