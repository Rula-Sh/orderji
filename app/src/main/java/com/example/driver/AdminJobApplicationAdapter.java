package com.example.driver;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminJobApplicationAdapter extends RecyclerView.Adapter<AdminJobApplicationAdapter.ViewHolder> {

    private final List<JobApplication> jobApplications;
    private final Context context;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(JobApplication jobApplication);
    }

    public AdminJobApplicationAdapter(Context context, List<JobApplication> jobApplications, OnItemClickListener listener) {
        this.context = context;
        this.jobApplications = jobApplications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.job_application_item, parent, false);
        return new ViewHolder(view);
    }

    // ViewHolder -> a design pattern used to optimize the performance of RecyclerView or ListView adapters.
    // It is essentially a helper class that holds references to the views for each data item in the list, avoiding repeated calls to findViewById during scrolling.

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobApplication jobApplication = jobApplications.get(position);
        String fullName = jobApplication.getPersonalInfo().getFirstName() + " " + jobApplication.getPersonalInfo().getLastName();
        holder.nameTextView.setText(fullName);
        holder.YearsOfExperienceTextView.setText(jobApplication.getPersonalInfo().getYearsOfExperience());
        holder.itemView.setOnClickListener(v -> listener.onItemClick(jobApplication));
    }

    @Override
    public int getItemCount() { return jobApplications.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, YearsOfExperienceTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.applicant_name);
            YearsOfExperienceTextView = itemView.findViewById(R.id.applicant_years_of_experience);
        }
    }
}
