package com.example.driver;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.List;

public class GeneralInfo implements Parcelable {

    private String id;
    private String adminComments;
    private String status;

    protected GeneralInfo() {
    }

    protected GeneralInfo(Parcel in) {
        id = in.readString();
        adminComments = in.readString();
        status = in.readString();
    }

    public static final Creator<GeneralInfo> CREATOR = new Creator<GeneralInfo>() {
        @Override
        public GeneralInfo createFromParcel(Parcel in) {
            return new GeneralInfo(in);
        }

        @Override
        public GeneralInfo[] newArray(int size) {
            return new GeneralInfo[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(adminComments);
        dest.writeString(status);
    }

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

}
