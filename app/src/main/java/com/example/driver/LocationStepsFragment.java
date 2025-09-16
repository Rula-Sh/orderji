package com.example.driver;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.fragment.app.Fragment;

public class LocationStepsFragment extends Fragment {

    private static final String ARG_IMAGE_RES_ID = "imageResId";
    private static final String ARG_VIDEO_RES_ID = "videoResId";
    private static final String ARG_DESCRIPTION = "description";

    public static LocationStepsFragment newInstance(int imageResId, int videoResId, String description) {
        LocationStepsFragment fragment = new LocationStepsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_IMAGE_RES_ID, imageResId);
        args.putInt(ARG_VIDEO_RES_ID, videoResId);
        args.putString(ARG_DESCRIPTION, description);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.location_steps_fragment, container, false);

        ImageView imageView = view.findViewById(R.id.imageView);
        VideoView videoView = view.findViewById(R.id.videoView);
        TextView textView = view.findViewById(R.id.textView);

        Bundle args = getArguments();
        if (args != null) {
            int imageResId = args.getInt(ARG_IMAGE_RES_ID);
            int videoResId = args.getInt(ARG_VIDEO_RES_ID);
            String description = args.getString(ARG_DESCRIPTION);

            if (imageResId != 0) {
                imageView.setImageResource(imageResId);
                videoView.setVisibility(View.GONE);
            } else if (videoResId != 0) {
                imageView.setVisibility(View.GONE);
                videoView.setVisibility(View.VISIBLE);
                videoView.setVideoURI(Uri.parse("android.resource://" + requireContext().getPackageName() + "/" + videoResId));
                videoView.start();
            }

            textView.setText(description);


            textView.setText(description);
        }

        return view;
    }
}
