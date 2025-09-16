package com.example.driver;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.List;

public class PerformanceInfo implements Parcelable {

    private String todayDeliveries, todayEarnings, todayHoursWorked,
            lastWeekDeliveries, lastWeekTotalEarnings, lastWeekHoursWorked,
            lastMonthDeliveries, lastMonthTotalEarnings, LastMonthHoursWorked,
            ratingAverage, totalNumberOfRatings, totalNumberOfComments, totalDeliveries,
            acceptanceRate, completionRate, avgDeliveryDuration, avgOnTimeDelivery;
    private List<String> reviews;

    protected PerformanceInfo() {
    }

    protected PerformanceInfo(Parcel in) {
        todayDeliveries = in.readString();
        todayEarnings = in.readString();
        todayHoursWorked = in.readString();
        lastWeekDeliveries = in.readString();
        lastWeekTotalEarnings = in.readString();
        lastWeekHoursWorked = in.readString();
        lastMonthDeliveries = in.readString();
        lastMonthTotalEarnings = in.readString();
        LastMonthHoursWorked = in.readString();
        ratingAverage = in.readString();
        totalNumberOfRatings = in.readString();
        totalNumberOfComments = in.readString();
        totalDeliveries = in.readString();
        acceptanceRate = in.readString();
        completionRate = in.readString();
        avgDeliveryDuration = in.readString();
        avgOnTimeDelivery = in.readString();
        reviews = in.createStringArrayList();
    }

    public static final Creator<PerformanceInfo> CREATOR = new Creator<PerformanceInfo>() {
        @Override
        public PerformanceInfo createFromParcel(Parcel in) {
            return new PerformanceInfo(in);
        }

        @Override
        public PerformanceInfo[] newArray(int size) {
            return new PerformanceInfo[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(todayDeliveries);
        dest.writeString(todayEarnings);
        dest.writeString(todayHoursWorked);
        dest.writeString(lastWeekDeliveries);
        dest.writeString(lastWeekTotalEarnings);
        dest.writeString(lastWeekHoursWorked);
        dest.writeString(lastMonthDeliveries);
        dest.writeString(lastMonthTotalEarnings);
        dest.writeString(LastMonthHoursWorked);
        dest.writeString(ratingAverage);
        dest.writeString(totalNumberOfRatings);
        dest.writeString(totalNumberOfComments);
        dest.writeString(totalDeliveries);
        dest.writeString(acceptanceRate);
        dest.writeString(completionRate);
        dest.writeString(avgDeliveryDuration);
        dest.writeString(avgOnTimeDelivery);
        dest.writeStringList(reviews);
    }

    public String getTodayDeliveries() {
        return todayDeliveries;
    }

    public void setTodayDeliveries(String todayDeliveries) {
        this.todayDeliveries = todayDeliveries;
    }

    public String getTodayEarnings() {
        return todayEarnings;
    }

    public void setTodayEarnings(String todayEarnings) {
        this.todayEarnings = todayEarnings;
    }

    public String getTodayHoursWorked() {
        return todayHoursWorked;
    }

    public void setTodayHoursWorked(String todayHoursWorked) {
        this.todayHoursWorked = todayHoursWorked;
    }

    public String getLastWeekDeliveries() {
        return lastWeekDeliveries;
    }

    public void setLastWeekDeliveries(String lastWeekDeliveries) {
        this.lastWeekDeliveries = lastWeekDeliveries;
    }

    public String getLastWeekTotalEarnings() {
        return lastWeekTotalEarnings;
    }

    public void setLastWeekTotalEarnings(String lastWeekTotalEarnings) {
        this.lastWeekTotalEarnings = lastWeekTotalEarnings;
    }

    public String getLastWeekHoursWorked() {
        return lastWeekHoursWorked;
    }

    public void setLastWeekHoursWorked(String lastWeekHoursWorked) {
        this.lastWeekHoursWorked = lastWeekHoursWorked;
    }

    public String getLastMonthDeliveries() {
        return lastMonthDeliveries;
    }

    public void setLastMonthDeliveries(String lastMonthDeliveries) {
        this.lastMonthDeliveries = lastMonthDeliveries;
    }

    public String getLastMonthTotalEarnings() {
        return lastMonthTotalEarnings;
    }

    public void setLastMonthTotalEarnings(String lastMonthTotalEarnings) {
        this.lastMonthTotalEarnings = lastMonthTotalEarnings;
    }

    public String getLastMonthHoursWorked() {
        return LastMonthHoursWorked;
    }

    public void setLastMonthHoursWorked(String lastMonthHoursWorked) {
        LastMonthHoursWorked = lastMonthHoursWorked;
    }

    public String getRatingAverage() {
        return ratingAverage;
    }

    public void setRatingAverage(String ratingAverage) {
        this.ratingAverage = ratingAverage;
    }

    public String getTotalNumberOfRatings() {
        return totalNumberOfRatings;
    }

    public void setTotalNumberOfRatings(String totalNumberOfRatings) {
        this.totalNumberOfRatings = totalNumberOfRatings;
    }

    public String getTotalNumberOfComments() {
        return totalNumberOfComments;
    }

    public void setTotalNumberOfComments(String totalNumberOfComments) {
        this.totalNumberOfComments = totalNumberOfComments;
    }

    public String getTotalDeliveries() {
        return totalDeliveries;
    }

    public void setTotalDeliveries(String totalDeliveries) {
        this.totalDeliveries = totalDeliveries;
    }

    public String getAcceptanceRate() {
        return acceptanceRate;
    }

    public void setAcceptanceRate(String acceptanceRate) {
        this.acceptanceRate = acceptanceRate;
    }

    public String getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(String completionRate) {
        this.completionRate = completionRate;
    }

    public String getAvgDeliveryDuration() {
        return avgDeliveryDuration;
    }

    public void setAvgDeliveryDuration(String avgDeliveryDuration) {
        this.avgDeliveryDuration = avgDeliveryDuration;
    }

    public String getAvgOnTimeDelivery() {
        return avgOnTimeDelivery;
    }

    public void setAvgOnTimeDelivery(String avgOnTimeDelivery) {
        this.avgOnTimeDelivery = avgOnTimeDelivery;
    }

    public List<String> getReviews() {
        return reviews;
    }

    public void setReviews(List<String> reviews) {
        this.reviews = reviews;
    }
}
