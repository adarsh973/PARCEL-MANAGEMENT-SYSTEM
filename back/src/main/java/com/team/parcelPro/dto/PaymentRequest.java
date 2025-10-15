/**
 * @Author: Anurag Srivastav
 * 
 * DTO class for payment processing request.
 * Contains card details and booking ID for payment processing.
 */
package com.team.parcelPro.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class PaymentRequest {
    /** ID of booking to pay for */
    @NotNull
    private Long bookingId;
    
    /** Credit/debit card number */
    @NotBlank
    private String cardNumber;
    
    /** Card expiry date */
    @NotBlank
    private String expiryDate;
    
    /** Card CVV code */
    @NotBlank
    private String cvv;
    
    /** Name on the card */
    @NotBlank
    private String cardholderName;
    
    /**
     * Default constructor
     */
    public PaymentRequest() {}
    
    // Getters and Setters
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
    
    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }
    
    public String getCardholderName() { return cardholderName; }
    public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }
}