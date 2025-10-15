/**
 * @Author: Anurag Srivastav
 * 
 * This file contains Payment entity for handling payment transactions.
 * Stores payment details, transaction status and links to booking.
 */
package com.team.parcelPro.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    /** Primary key for payment table */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** Booking for which payment is made */
    @OneToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
    
    /** Unique transaction ID from payment gateway */
    private String transactionId;
    
    /** Payment amount */
    private BigDecimal amount;
    
    /** Masked card number for reference */
    private String cardNumber;
    
    /** Name on the card */
    private String cardholderName;
    
    /** Current status of payment */
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;
    
    /** When payment was processed */
    private LocalDateTime paymentDate = LocalDateTime.now();
    
    /** Enum for payment status */
    public enum Status {
        PENDING, SUCCESS, FAILED
    }
    
    /**
     * Default constructor for JPA
     */
    public Payment() {}
    
    /** Gets payment ID */
    public Long getId() { return id; }
    /** Sets payment ID */
    public void setId(Long id) { this.id = id; }
    
    /** Gets associated booking */
    public Booking getBooking() { return booking; }
    /** Sets associated booking */
    public void setBooking(Booking booking) { this.booking = booking; }
    
    /** Gets transaction ID */
    public String getTransactionId() { return transactionId; }
    /** Sets transaction ID */
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    /** Gets payment amount */
    public BigDecimal getAmount() { return amount; }
    /** Sets payment amount */
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    /** Gets masked card number */
    public String getCardNumber() { return cardNumber; }
    /** Sets masked card number */
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    
    /** Gets cardholder name */
    public String getCardholderName() { return cardholderName; }
    /** Sets cardholder name */
    public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }
    
    /** Gets payment status */
    public Status getStatus() { return status; }
    /** Sets payment status */
    public void setStatus(Status status) { this.status = status; }
    
    /** Gets payment date */
    public LocalDateTime getPaymentDate() { return paymentDate; }
    /** Sets payment date */
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
}