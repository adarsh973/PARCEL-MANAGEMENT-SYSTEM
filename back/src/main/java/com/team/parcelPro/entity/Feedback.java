/**
 * @Author: Abbas Zaidi
 * 
 * This file contains Feedback entity for storing customer feedback.
 * Allows customers to rate and review their delivery experience.
 */
package com.team.parcelPro.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks")
public class Feedback {
    /** Primary key for feedback table */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Booking for which feedback is given */
    @ManyToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;

    /** Customer who gave the feedback */
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;

    /** Detailed feedback description */
    private String description;

    /** Rating out of 5 stars */
    private Integer rating;

    /** When feedback was submitted */
    private LocalDateTime feedbackDate = LocalDateTime.now();

    /**
     * Default constructor for JPA
     */
    public Feedback() {
    }

    /** Gets feedback ID */
    public Long getId() {
        return id;
    }

    /** Sets feedback ID */
    public void setId(Long id) {
        this.id = id;
    }

    /** Gets associated booking */
    public Booking getBooking() {
        return booking;
    }

    /** Sets associated booking */
    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    /** Gets customer who gave feedback */
    public User getCustomer() {
        return customer;
    }

    /** Sets customer who gave feedback */
    public void setCustomer(User customer) {
        this.customer = customer;
    }

    /** Gets feedback description */
    public String getDescription() {
        return description;
    }

    /** Sets feedback description */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Gets rating out of 5 */
    public Integer getRating() {
        return rating;
    }

    /** Sets rating out of 5 */
    public void setRating(Integer rating) {
        this.rating = rating;
    }

    /** Gets feedback submission date */
    public LocalDateTime getFeedbackDate() {
        return feedbackDate;
    }

    /** Sets feedback submission date */
    public void setFeedbackDate(LocalDateTime feedbackDate) {
        this.feedbackDate = feedbackDate;
    }
}