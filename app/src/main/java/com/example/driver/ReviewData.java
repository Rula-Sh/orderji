package com.example.driver;

public class ReviewData {

    private String customerProfilePictureURLFile, customerFullName, customerId, customerRating, customerReview, orderId, reviewDate;

    public ReviewData(){

    }

    public ReviewData(String customerProfilePictureURLFile, String customerFullName, String customerId, String customerRating,
                      String customerReview, String orderId, String reviewDate){
        this.customerProfilePictureURLFile = customerProfilePictureURLFile;
        this.customerFullName=customerFullName;
        this.customerId=customerId;
        this.customerRating=customerRating;
        this.customerReview=customerReview;
        this.orderId=orderId;
        this.reviewDate=reviewDate;
    }

    public String getCustomerProfilePictureURLFile() {
        return customerProfilePictureURLFile;
    }

    public void setCustomerProfilePictureURLFile(String customerProfilePictureURLFile) {
        this.customerProfilePictureURLFile = customerProfilePictureURLFile;
    }

    public String getCustomerFullName() {
        return customerFullName;
    }

    public void setCustomerFullName(String customerFullName) {
        this.customerFullName = customerFullName;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerRating() {
        return customerRating;
    }

    public void setCustomerRating(String customerRating) {
        this.customerRating = customerRating;
    }

    public String getCustomerReview() {
        return customerReview;
    }

    public void setCustomerReview(String customerReview) {
        this.customerReview = customerReview;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(String reviewDate) {
        this.reviewDate = reviewDate;
    }
}
