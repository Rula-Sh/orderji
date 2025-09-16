package com.example.driver;

import android.os.Parcel;
import android.os.Parcelable;

// Inner class to represent PersonalInfo
public class PersonalInfo implements Parcelable {

    private String dateOfBirth, driverLicenseURLFile, email, yearsOfExperience, firstName, iban,
            inspectionReportURLFile, lastName, location, nationalIdURLFile, phoneNumber,
            profilePictureURLFile, vehicleInsuranceURLFile, vehicleLicenseURLFile,
            vehicleMake, vehicleModel, vehicleRegistrationNumber, vehicleType, vehicleYear, vehiclesDriven;
    String fullName = getFullName();

    public PersonalInfo() {
    }

    protected PersonalInfo(Parcel in) {
        dateOfBirth = in.readString();
        driverLicenseURLFile = in.readString();
        email = in.readString();
        yearsOfExperience = in.readString();
        firstName = in.readString();
        iban = in.readString();
        inspectionReportURLFile = in.readString();
        lastName = in.readString();
        location = in.readString();
        nationalIdURLFile = in.readString();
        phoneNumber = in.readString();
        profilePictureURLFile = in.readString();
        vehicleInsuranceURLFile = in.readString();
        vehicleLicenseURLFile = in.readString();
        vehicleMake = in.readString();
        vehicleModel = in.readString();
        vehicleRegistrationNumber = in.readString();
        vehicleType = in.readString();
        vehicleYear = in.readString();
        vehiclesDriven = in.readString();
    }

    public static final Creator<PersonalInfo> CREATOR = new Creator<PersonalInfo>() {
        @Override
        public PersonalInfo createFromParcel(Parcel in) {
            return new PersonalInfo(in);
        }

        @Override
        public PersonalInfo[] newArray(int size) {
            return new PersonalInfo[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(dateOfBirth);
        dest.writeString(driverLicenseURLFile);
        dest.writeString(email);
        dest.writeString(yearsOfExperience);
        dest.writeString(firstName);
        dest.writeString(iban);
        dest.writeString(inspectionReportURLFile);
        dest.writeString(lastName);
        dest.writeString(location);
        dest.writeString(nationalIdURLFile);
        dest.writeString(phoneNumber);
        dest.writeString(profilePictureURLFile);
        dest.writeString(vehicleInsuranceURLFile);
        dest.writeString(vehicleLicenseURLFile);
        dest.writeString(vehicleMake);
        dest.writeString(vehicleModel);
        dest.writeString(vehicleRegistrationNumber);
        dest.writeString(vehicleType);
        dest.writeString(vehicleYear);
        dest.writeString(vehiclesDriven);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void setDriverCardDetails(String profilePictureURLFile, String fullName, String phoneNumber) {
        this.profilePictureURLFile = profilePictureURLFile;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }

    // Getter and Setter methods for each field in PersonalInfo
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public String getNationalIdURLFile() {
        return nationalIdURLFile;
    }

    public void setNationalIdURLFile(String nationalIdURLFile) {
        this.nationalIdURLFile = nationalIdURLFile;
    }

    public String getProfilePictureURLFile() {
        return profilePictureURLFile;
    }

    public void setProfilePictureURLFile(String profilePictureURLFile) {
        this.profilePictureURLFile = profilePictureURLFile;
    }

    public String getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(String yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getVehiclesDriven() {
        return vehiclesDriven;
    }

    public void setVehiclesDriven(String vehiclesDriven) {
        this.vehiclesDriven = vehiclesDriven;
    }

    public String getDriverLicenseURLFile() {
        return driverLicenseURLFile;
    }

    public void setDriverLicenseURLFile(String driverLicenseURLFile) {
        this.driverLicenseURLFile = driverLicenseURLFile;
    }

    public String getVehicleLicenseURLFile() {
        return vehicleLicenseURLFile;
    }

    public void setVehicleLicenseURLFile(String vehicleLicenseURLFile) {
        this.vehicleLicenseURLFile = vehicleLicenseURLFile;
    }

    public String getVehicleRegistrationNumber() {
        return vehicleRegistrationNumber;
    }

    public void setVehicleRegistrationNumber(String vehicleRegistrationNumber) {
        this.vehicleRegistrationNumber = vehicleRegistrationNumber;
    }

    public String getVehicleInsuranceURLFile() {
        return vehicleInsuranceURLFile;
    }

    public void setVehicleInsuranceURLFile(String vehicleInsuranceURLFile) {
        this.vehicleInsuranceURLFile = vehicleInsuranceURLFile;
    }

    public String getVehicleInfo() {
        return vehicleMake + ", " + vehicleModel + ", " + vehicleType + ", " + vehicleYear;
    }

    public void setVehicleInfo(String vehicleMake, String vehicleModel, String vehicleType, String vehicleYear) {
        this.vehicleMake = vehicleMake;
        this.vehicleModel = vehicleModel;
        this.vehicleType = vehicleType;
        this.vehicleYear = vehicleYear;
    }

    public String getVehicleMake() {
        return vehicleMake;
    }

    public void setVehicleMake(String vehicleMake) {
        this.vehicleMake = vehicleMake;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVehicleYear() {
        return vehicleYear;
    }

    public void setVehicleYear(String vehicleYear) {
        this.vehicleYear = vehicleYear;
    }

    public String getInspectionReportURLFile() {
        return inspectionReportURLFile;
    }

    public void setInspectionReportURLFile(String inspectionReportURLFile) {
        this.inspectionReportURLFile = inspectionReportURLFile;
    }

}
