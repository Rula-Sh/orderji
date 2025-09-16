package com.example.driver;

import android.os.Parcel;
import android.os.Parcelable;

public class JobApplication implements Parcelable {
    private String id;
    private String adminComments;
    private String status;
    private PersonalInfo personalInfo;

    public JobApplication() {
    }

    protected JobApplication(Parcel in) {
        id = in.readString();
        adminComments = in.readString();
        status = in.readString();
        personalInfo = in.readParcelable(PersonalInfo.class.getClassLoader());
    }

    public static final Creator<JobApplication> CREATOR = new Creator<JobApplication>() {
        @Override
        public JobApplication createFromParcel(Parcel in) {
            return new JobApplication(in);
        }

        @Override
        public JobApplication[] newArray(int size) {
            return new JobApplication[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(adminComments);
        dest.writeString(status);
        dest.writeParcelable(personalInfo, flags);
    }

    // Getter and Setter methods
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAdminComments() {
        return adminComments;
    }

    public void setAdminComments(String adminComments) {
        this.adminComments = adminComments;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public PersonalInfo getPersonalInfo() {
        return personalInfo;
    }

    public void setPersonalInfo(PersonalInfo personalInfo) {
        this.personalInfo = personalInfo;
    }

}
