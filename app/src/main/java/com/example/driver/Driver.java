package com.example.driver;

import android.os.Parcel;
import android.os.Parcelable;

public class Driver implements Parcelable {
// Parcelable -> is used to set and get data between classes with better performance and efficiency

    private GeneralInfo generalInfo;
    private PersonalInfo personalInfo;
    private PerformanceInfo performanceInfo;

    public Driver() {
    }

    public Driver(PersonalInfo personalInfo) {
        this.personalInfo = personalInfo;
    }

    protected Driver(Parcel in) {
        generalInfo =  in.readParcelable(GeneralInfo.class.getClassLoader());
        personalInfo = in.readParcelable(PersonalInfo.class.getClassLoader());
        performanceInfo = in.readParcelable(PerformanceInfo.class.getClassLoader());
    }


    public static final Creator<Driver> CREATOR = new Creator<Driver>() {
        @Override
        public Driver createFromParcel(Parcel in) {
            return new Driver(in);
        }

        @Override
        public Driver[] newArray(int size) {
            return new Driver[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(generalInfo, flags);
        dest.writeParcelable(personalInfo, flags);
        dest.writeParcelable(performanceInfo, flags);
    }

    public GeneralInfo getGeneralInfo() {
        return generalInfo;
    }

    public void setGeneralInfo(GeneralInfo generalInfo) {
        this.generalInfo = generalInfo;
    }


    public PersonalInfo getPersonalInfo() {
        return personalInfo;
    }

    public void setPersonalInfo(PersonalInfo personalInfo) {
        this.personalInfo = personalInfo;
    }

    public PerformanceInfo getPerformanceInfo() {
        return performanceInfo;
    }

    public void setPerformanceInfo(PerformanceInfo performanceInfo) {
        this.performanceInfo = performanceInfo;
    }
}

