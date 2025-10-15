/**
 * @Author: Abbas Zaidi
 * 
 * Service class handling feedback-related business logic.
 * Supports submitting feedback for delivered bookings and retrieving feedbacks.
 */
package com.team.parcelPro.service;

import com.team.parcelPro.entity.Feedback;
import com.team.parcelPro.entity.Booking;
import com.team.parcelPro.entity.User;
import com.team.parcelPro.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private BookingService bookingService;

    /**
     * Submits feedback for a specific booking by a customer.
     *
     * @param bookingId   ID of the booking for which feedback is being submitted
     * @param description Feedback description or comments
     * @param rating      Rating given by the customer (e.g., 1-5)
     * @param customer    Customer submitting the feedback
     * @return Saved Feedback entity
     * @throws RuntimeException if the customer is not authorized or booking is not
     *                          delivered
     */
    public Feedback submitFeedback(Long bookingId, String description, Integer rating, User customer) {
        Booking booking = bookingService.findById(bookingId);

        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("Unauthorized to provide feedback for this booking");
        }

        if (!booking.getStatus().equals(Booking.Status.DELIVERED)) {
            throw new RuntimeException("Can only provide feedback for delivered parcels");
        }

        Feedback feedback = new Feedback();
        feedback.setBooking(booking);
        feedback.setCustomer(customer);
        feedback.setDescription(description);
        feedback.setRating(rating);

        return feedbackRepository.save(feedback);
    }

    /**
     * Retrieves all feedback entries in the system.
     * Accessible to authenticated users.
     *
     * @return List of all Feedback entities
     */
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    /**
     * Retrieves feedback associated with a specific booking for a customer.
     *
     * @param bookingId Booking ID
     * @param customer  Customer requesting the feedback
     * @return Feedback entity for the given booking
     * @throws RuntimeException if the customer is not authorized
     */
    public Feedback getFeedbackByBooking(Long bookingId, User customer) {
        Booking booking = bookingService.findById(bookingId);

        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("Unauthorized to view feedback for this booking");
        }

        return feedbackRepository.findByBooking(booking);
    }
}
