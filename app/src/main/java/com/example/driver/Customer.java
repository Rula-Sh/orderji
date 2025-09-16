package com.example.driver;

public class Customer {

    String customerFirstName, customerLastName, customerPhoneNumber, customerEmail, customerPassword, customerIBAN, profilePictureURLFile;

    public Customer() {
    }

    public Customer(String customerFirstName, String customerLastName, String customerPhoneNumber, String customerEmail, String customerPassword, String customerIBAN, String profilePictureURLFile) {
        this.customerFirstName = customerFirstName;
        this.customerLastName = customerLastName;
        this.customerPhoneNumber = customerPhoneNumber;
        this.customerEmail = customerEmail;
        this.customerPassword = customerPassword;
        this.customerIBAN = customerIBAN;
        this.profilePictureURLFile = profilePictureURLFile;
    }

    public String getCustomerFirstName() {
        return customerFirstName;
    }

    public void setCustomerFirstName(String customerFirstName) {
        this.customerFirstName = customerFirstName;
    }

    public String getCustomerLastName() {
        return customerLastName;
    }

    public void setCustomerLastName(String customerLastName) {
        this.customerLastName = customerLastName;
    }

    public String getCustomerPhoneNumber() {
        return customerPhoneNumber;
    }

    public void setCustomerPhoneNumber(String customerPhoneNumber) {
        this.customerPhoneNumber = customerPhoneNumber;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPassword() {
        return customerPassword;
    }

    public void setCustomerPassword(String customerPassword) {
        this.customerPassword = customerPassword;
    }

    public String getCustomerIBAN() {
        return customerIBAN;
    }

    public void setCustomerIBAN(String customerIBAN) {
        this.customerIBAN = customerIBAN;
    }

    public String getProfilePictureURLFile() {
        return profilePictureURLFile;
    }

    public void setProfilePictureURLFile(String profilePictureURLFile) {
        this.profilePictureURLFile = profilePictureURLFile;
    }
}
