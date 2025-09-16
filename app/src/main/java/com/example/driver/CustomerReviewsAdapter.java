package com.example.driver;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;

public class CustomerReviewsAdapter extends RecyclerView.Adapter<CustomerReviewsAdapter.ViewHolder> {

    Context context;
    List<ReviewData> Reviews;

    public CustomerReviewsAdapter(Context context, List<ReviewData> Reviews) {
        this.context = context;
        this.Reviews = Reviews;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new CustomerReviewsAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReviewData driverReview = Reviews.get(position);

        String customerFullName =  driverReview.getCustomerFullName();
        String customerRating =  driverReview.getCustomerRating();
        String customerComment =  driverReview.getCustomerReview();
        String customerProfilePictureUrl =  driverReview.getCustomerProfilePictureURLFile();

        holder.customerFullNameTV.setText(customerFullName);
        holder.customerCommentTV.setText(customerComment);

        Log.d("CustomerProfilePictureURL", "URL: " + customerProfilePictureUrl);
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();

        Glide.get(context).getRegistry().replace(
                GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory((Call.Factory) okHttpClient)
        );

        Glide.with(context)
                .load(customerProfilePictureUrl)
                .placeholder(R.drawable.profile_icon)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        Log.e("GlideError", "Failed to load image", e);
                        return false; // Returning false to let Glide handle the error case
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        return false; // Returning false to let Glide handle the success case
                    }
                })
                .into(holder.customerProfilePictureIV);



        // Parse the rating and round to the nearest half
        double rating = Double.parseDouble(customerRating);
        int roundedRating = (int) Math.round(rating * 2);
        ImageView[] stars = {holder.star1IV, holder.star2IV, holder.star3IV, holder.star4IV, holder.star5IV};

        // Set the stars based on the rounded rating
        for (int i = 0; i < stars.length; i++) {
            if (roundedRating >= (i + 1) * 2) {
                stars[i].setImageResource(R.drawable.star_filled); // Full star
            } else if (roundedRating == (i * 2 + 1)) {
                stars[i].setImageResource(R.drawable.star_half_full); // Half star
            } else {
                stars[i].setImageResource(R.drawable.star_bordered); // Empty star
            }
        }
    }

    @Override
    public int getItemCount() {
        return Reviews.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView customerProfilePictureIV;
        TextView customerFullNameTV, customerCommentTV;
        ImageView star1IV, star2IV, star3IV, star4IV, star5IV;

        ViewHolder(View itemView) {
            super(itemView);
            customerProfilePictureIV = itemView.findViewById(R.id.ic_customer_profile_picture);
            customerFullNameTV = itemView.findViewById(R.id.customer_full_name);
            star1IV = itemView.findViewById(R.id.star1);
            star2IV = itemView.findViewById(R.id.star2);
            star3IV = itemView.findViewById(R.id.star3);
            star4IV = itemView.findViewById(R.id.star4);
            star5IV = itemView.findViewById(R.id.star5);
            customerCommentTV = itemView.findViewById(R.id.tv_customer_comment);
        }
    }
}
