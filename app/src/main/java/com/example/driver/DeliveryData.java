package com.example.driver;

import android.util.Log;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// the difference between the old v and the new v when i had the notifications problem...
// created the variables dateAccepted, dateFinished, driverId
// created the methods getDateAccepted, setDateAccepted, getAcceptedAge, getDateFinished, setDateFinished, getFinishedAge, setOrderId, setCustomerFullName, setCustomerId, setDriverId, setCustomerPhoneNumber, setDeliveryDescription, setDeliveryType, setFromLocationA, setToLocation2A, setToLocation3A, setToLocation4A, setToLocationB, setOrderContents, setPaymentMethod

public class DeliveryData {
    private String orderId;
    private String dateCreated;
    private String dateAccepted;
    private String dateFinished;
    private String dateCanceled;
    private String customerFullName;
    private String customerId;
//    private String customerIban;
    private String driverId;
    private String assignedDriver;
    private String driverFullName;
    private String driverPhoneNumber;
    private String customerPhoneNumber;
    private String deliveryDescription;
    private String deliveryType;
    private String fromLocationA;
    private String toLocation2A;
    private String toLocation3A;
    private String toLocation4A;
    private String toLocationB;
    private String orderContents;
    private String orderWeight;
    private String paymentMethod;
    private String status;
    private String cost;
    private String directionsURL;
    private String fromCoordinates;
    private String toCoordinates;

    public DeliveryData() {
    }

    // Constructor with all fields
    public DeliveryData(String orderId, String dateCreated, String dateAccepted, String dateFinished, String dateCanceled,
                        String customerFullName, String customerId, String customerIban, String driverId, String driverFullName, String assignedDriver, String driverPhoneNumber,
                        String customerPhoneNumber, String deliveryDescription, String deliveryType,
                        String fromLocationA, String toLocation2A, String toLocation3A,
                        String toLocation4A, String toLocationB, String orderContents,
                        String orderWeight, String paymentMethod, String status, String cost, String directionsURL, String fromCoordinates, String toCoordinates) {
        this.orderId = orderId;
        this.dateCreated = dateCreated;
        this.dateAccepted = dateAccepted;
        this.dateFinished = dateFinished;
        this.dateCanceled = dateCanceled;
        this.customerFullName = customerFullName;
        this.customerId = customerId;
//        this.customerIban = customerIban;
        this.driverId = driverId;
        this.driverFullName = driverFullName;
        this.assignedDriver = assignedDriver;
        this.driverPhoneNumber = driverPhoneNumber;
        this.customerPhoneNumber = customerPhoneNumber;
        this.deliveryDescription = deliveryDescription;
        this.deliveryType = deliveryType;
        this.fromLocationA = fromLocationA;
        this.toLocation2A = toLocation2A;
        this.toLocation3A = toLocation3A;
        this.toLocation4A = toLocation4A;
        this.toLocationB = toLocationB;
        this.orderContents = orderContents;
        this.orderWeight = orderWeight;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.cost = cost;
        this.directionsURL = directionsURL;
        this.fromCoordinates = fromCoordinates;
        this.toCoordinates = toCoordinates;
    }

    // Getters
    public String getOrderId() {
        return orderId;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String orderDateCreated) {
        this.dateCreated = orderDateCreated;
    }

    public String getOrderAge() {
        Log.d("test1", getDateCreated());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime orderCreatedAt = LocalDateTime.parse(getDateCreated(), formatter);
        Log.d("test11", orderCreatedAt.toString());
        return getTimeElapsed(orderCreatedAt);
    }

    public String getDateAccepted() {
        return dateAccepted;
    }

    public void setDateAccepted(String orderDateAccepted) {
        this.dateAccepted = orderDateAccepted;
    }

    public String getAcceptedAge() {
        if (getDateAccepted() == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime orderAcceptedAt = LocalDateTime.parse(getDateAccepted(), formatter);
        return getTimeElapsed(orderAcceptedAt);
    }

    public String getDateFinished() {
        return dateFinished;
    }

    public String getDateCanceled() {
        return dateCanceled;
    }

    public void setDateFinished(String orderDateFinished) {
        this.dateFinished = orderDateFinished;
    }


    public void setDateCanceled(String orderDateCanceled) {
        this.dateCanceled = orderDateCanceled;
    }

    public String getFinishedAge() {
        if (getDateFinished() == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime orderFinishedAt = LocalDateTime.parse(getDateFinished(), formatter);

        return getTimeElapsed(orderFinishedAt);
    }


    public String getCustomerFullName() {
        return customerFullName;
    }

    public String getCustomerId() {
        return customerId;
    }


//    public String getCustomerIban() {
//
//        if (customerIban != null) {
//            return customerIban;
//        }
//        return null;
//    }

    public String getDriverId() {
        return driverId;
    }//added from old version

    public String getDriverFullName() {
        return driverFullName;
    }

    public String getAssignedDriver() {
        return assignedDriver;
    }

    public String getDriverPhoneNumber() {
        return driverPhoneNumber;
    }

    public String getCustomerPhoneNumber() {
        return customerPhoneNumber;
    }

    public String getDeliveryDescription() {
        return deliveryDescription;
    }

    public String getDeliveryType() {
        return deliveryType;
    }

    public String getFromLocationA() {
        return fromLocationA;
    }

    public String getToLocation2A() {
        return toLocation2A;
    }

    public String getToLocation3A() {
        return toLocation3A;
    }

    public String getToLocation4A() {
        return toLocation4A;
    }

    public String getToLocationB() {
        return toLocationB;
    }

    public String getOrderContents() {
        return orderContents;
    }

    public String getOrderWeight() {
        return orderWeight;
    }

    public String getStatus() {
        return status;
    }

    public String getCost() {
        return cost;
    }

    public String getDirectionsURL() {
        return directionsURL;
    }

    public String getFromCoordinates() {
        return fromCoordinates;
    }

    public String getToCoordinates() {
        return toCoordinates;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setCustomerFullName(String customerFullName) {
        this.customerFullName = customerFullName;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

//    public void setCustomerIban(String customerIban) {
//        this.customerIban = customerIban;
//    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public void setCustomerPhoneNumber(String customerPhoneNumber) {
        this.customerPhoneNumber = customerPhoneNumber;
    }

    public void setDeliveryDescription(String deliveryDescription) {
        this.deliveryDescription = deliveryDescription;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    public void setFromLocationA(String fromLocationA) {
        this.fromLocationA = fromLocationA;
    }

    public void setToLocation2A(String toLocation2A) {
        this.toLocation2A = toLocation2A;
    }

    public void setToLocation3A(String toLocation3A) {
        this.toLocation3A = toLocation3A;
    }

    public void setToLocation4A(String toLocation4A) {
        this.toLocation4A = toLocation4A;
    }

    public void setToLocationB(String toLocationB) {
        this.toLocationB = toLocationB;
    }

    public void setOrderContents(String orderContents) {
        this.orderContents = orderContents;
    }

    public void setOrderWeight(String orderWeight) {
        this.orderWeight = orderWeight;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCost(String cost) {
        this.cost = cost;
    }

    public void setDirectionsURL(String directionsURL) {
        this.directionsURL = directionsURL;
    }

    public void setFromCoordinates(String fromCoordinates) {
        this.fromCoordinates = fromCoordinates;
    }

    public void setToCoordinates(String toCoordinates) {
        this.toCoordinates = toCoordinates;
    }


    public void setAssignedDriver(String assignedDriver) {
        this.assignedDriver = assignedDriver;
    }

    public void setDriverFullName(String driverFullName) {
        this.driverFullName = driverFullName;
    }

    public void setDriverPhoneNumber(String driverPhoneNumber) {
        this.driverPhoneNumber = driverPhoneNumber;
    }

    public String getTimeElapsed(LocalDateTime timeAt) {
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(timeAt, now);


        Log.d("test2", duration.toString());

        long days = duration.toDays();
        if (days > 0) {
            return days + " days ago";
        }

        long hours = duration.toHours();
        if (hours > 0) {
            return hours + "h ago";
        }

        long minutes = duration.toMinutes();
        if (minutes > 0) {
            return minutes + "m ago";
        }

        long seconds = duration.getSeconds();
        return seconds + "s ago";
    }

}
