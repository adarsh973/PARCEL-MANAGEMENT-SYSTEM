/**
 * @Author: Abbas Zaidi
 * 
 * DTO class for parcel booking request.
 * Contains all details needed to create a new parcel booking.
 */
package com.team.parcelPro.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class BookingRequest {
    /** Name of person receiving the parcel */
    @NotBlank
    private String receiverName;

    /** Delivery address */
    @NotBlank
    private String receiverAddress;

    /** PIN code of delivery location */
    @NotBlank
    private String receiverPin;

    /** Contact number of receiver */
    @NotBlank
    private String receiverContact;

    /** Description of parcel contents */
    @NotBlank
    private String parcelDescription;

    /** Weight of parcel in grams */
    @NotNull
    private Double weightInGrams;

    /** Type of delivery service */
    @NotBlank
    private String deliveryType;

    /** Packing preference */
    @NotBlank
    private String packingPreference;

    /** Preferred pickup time */
    private String pickupTime;

    /** Preferred delivery time */
    private String dropoffTime;

    /**
     * Default constructor
     */
    public BookingRequest() {
    }

    // Getters and Setters
    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public String getReceiverPin() {
        return receiverPin;
    }

    public void setReceiverPin(String receiverPin) {
        this.receiverPin = receiverPin;
    }

    public String getReceiverContact() {
        return receiverContact;
    }

    public void setReceiverContact(String receiverContact) {
        this.receiverContact = receiverContact;
    }

    public String getParcelDescription() {
        return parcelDescription;
    }

    public void setParcelDescription(String parcelDescription) {
        this.parcelDescription = parcelDescription;
    }

    public Double getWeightInGrams() {
        return weightInGrams;
    }

    public void setWeightInGrams(Double weightInGrams) {
        this.weightInGrams = weightInGrams;
    }

    public String getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    public String getPackingPreference() {
        return packingPreference;
    }

    public void setPackingPreference(String packingPreference) {
        this.packingPreference = packingPreference;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public void setPickupTime(String pickupTime) {
        this.pickupTime = pickupTime;
    }

    public String getDropoffTime() {
        return dropoffTime;
    }

    public void setDropoffTime(String dropoffTime) {
        this.dropoffTime = dropoffTime;
    }
}