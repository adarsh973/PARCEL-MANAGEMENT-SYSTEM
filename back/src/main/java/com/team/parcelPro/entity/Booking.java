/**
 * Author: Abbas Zaidi
 * 
 * Booking entity stores all information about a parcel booking.
 * It includes details about the customer, receiver, parcel, timings, cost,
 * booking status, and payment status.
 */
package com.team.parcelPro.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "bookings")
public class Booking {

    /** Unique identifier for the booking */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Customer who created the booking */
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;

    /** Receiver's full name */
    private String receiverName;

    /** Receiver's address */
    private String receiverAddress;

    /** Receiver's postal code */
    private String receiverPin;

    /** Receiver's contact number */
    private String receiverContact;

    /** Description of the parcel */
    private String parcelDescription;

    /** Weight of the parcel in grams */
    private Double weightInGrams;

    /** Type of delivery: STANDARD, EXPRESS, SAME_DAY */
    private String deliveryType;

    /** Packing preference: BASIC or PREMIUM */
    private String packingPreference;

    /** Scheduled pickup time */
    private LocalDateTime pickupTime;

    /** Scheduled dropoff time */
    private LocalDateTime dropoffTime;

    /** Total service cost for this booking */
    private BigDecimal serviceCost;

    /** Current booking status */
    @Enumerated(EnumType.STRING)
    private Status status = Status.NEW;

    /** Payment status of the booking */
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    /** Date and time when the booking was created */
    private LocalDateTime bookingDate = LocalDateTime.now();

    /** Actual pickup date/time */
    private LocalDateTime pickupDate;

    /** Actual delivery date/time */
    private LocalDateTime deliveryDate;

    /** Cancellation date/time if booking is cancelled */
    private LocalDateTime cancelledDate;

    /** Booking status options */
    public enum Status {
        NEW, SCHEDULED, PICKED_UP, ASSIGNED, BOOKED, IN_TRANSIT, DELIVERED, CANCELLED
    }

    /** Payment status options */
    public enum PaymentStatus {
        PENDING, PAID, FAILED, REFUNDED
    }

    /** Default constructor */
    public Booking() {
    }

    // ------------------ Getters and Setters ------------------

    /** Returns the booking id */
    public Long getId() {
        return id;
    }

    /** Sets the booking id */
    public void setId(Long id) {
        this.id = id;
    }

    /** Returns the customer */
    public User getCustomer() {
        return customer;
    }

    /** Sets the customer */
    public void setCustomer(User customer) {
        this.customer = customer;
    }

    /** Returns the receiver's name */
    public String getReceiverName() {
        return receiverName;
    }

    /** Sets the receiver's name */
    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    /** Returns the receiver's address */
    public String getReceiverAddress() {
        return receiverAddress;
    }

    /** Sets the receiver's address */
    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    /** Returns the receiver's postal code */
    public String getReceiverPin() {
        return receiverPin;
    }

    /** Sets the receiver's postal code */
    public void setReceiverPin(String receiverPin) {
        this.receiverPin = receiverPin;
    }

    /** Returns the receiver's contact number */
    public String getReceiverContact() {
        return receiverContact;
    }

    /** Sets the receiver's contact number */
    public void setReceiverContact(String receiverContact) {
        this.receiverContact = receiverContact;
    }

    /** Returns the parcel description */
    public String getParcelDescription() {
        return parcelDescription;
    }

    /** Sets the parcel description */
    public void setParcelDescription(String parcelDescription) {
        this.parcelDescription = parcelDescription;
    }

    /** Returns the parcel weight in grams */
    public Double getWeightInGrams() {
        return weightInGrams;
    }

    /** Sets the parcel weight in grams */
    public void setWeightInGrams(Double weightInGrams) {
        this.weightInGrams = weightInGrams;
    }

    /** Returns the delivery type */
    public String getDeliveryType() {
        return deliveryType;
    }

    /** Sets the delivery type */
    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    /** Returns the packing preference */
    public String getPackingPreference() {
        return packingPreference;
    }

    /** Sets the packing preference */
    public void setPackingPreference(String packingPreference) {
        this.packingPreference = packingPreference;
    }

    /** Returns the scheduled pickup time */
    public LocalDateTime getPickupTime() {
        return pickupTime;
    }

    /** Sets the scheduled pickup time */
    public void setPickupTime(LocalDateTime pickupTime) {
        this.pickupTime = pickupTime;
    }

    /** Returns the scheduled dropoff time */
    public LocalDateTime getDropoffTime() {
        return dropoffTime;
    }

    /** Sets the scheduled dropoff time */
    public void setDropoffTime(LocalDateTime dropoffTime) {
        this.dropoffTime = dropoffTime;
    }

    /** Returns the service cost */
    public BigDecimal getServiceCost() {
        return serviceCost;
    }

    /** Sets the service cost */
    public void setServiceCost(BigDecimal serviceCost) {
        this.serviceCost = serviceCost;
    }

    /** Returns the booking status */
    public Status getStatus() {
        return status;
    }

    /** Sets the booking status */
    public void setStatus(Status status) {
        this.status = status;
    }

    /** Returns the payment status */
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    /** Sets the payment status */
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    /** Returns the booking creation date */
    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    /** Sets the booking creation date */
    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    /** Returns the actual pickup date */
    public LocalDateTime getPickupDate() {
        return pickupDate;
    }

    /** Sets the actual pickup date */
    public void setPickupDate(LocalDateTime pickupDate) {
        this.pickupDate = pickupDate;
    }

    /** Returns the actual delivery date */
    public LocalDateTime getDeliveryDate() {
        return deliveryDate;
    }

    /** Sets the actual delivery date */
    public void setDeliveryDate(LocalDateTime deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    /** Returns the cancellation date */
    public LocalDateTime getCancelledDate() {
        return cancelledDate;
    }

    /** Sets the cancellation date */
    public void setCancelledDate(LocalDateTime cancelledDate) {
        this.cancelledDate = cancelledDate;
    }
}
