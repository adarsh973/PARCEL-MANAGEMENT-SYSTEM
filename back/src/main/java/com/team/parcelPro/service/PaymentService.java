/**
 * @Author: Anurag Srivastav
 * 
 * Service class handling payment-related business logic.
 * Supports processing payments, retrieving payment details, 
 * and updating booking/payment status based on payment outcome.
 */
package com.team.parcelPro.service;

import com.team.parcelPro.entity.Payment;
import com.team.parcelPro.entity.Booking;
import com.team.parcelPro.repository.PaymentRepository;
import com.team.parcelPro.dto.PaymentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingService bookingService;

    /**
     * Processes a payment request for a booking.
     * Updates booking and payment status based on success or failure.
     *
     * @param request PaymentRequest containing bookingId, card details, and
     *                cardholder name
     * @return Saved Payment entity with transaction details and status
     */
    public Payment processPayment(PaymentRequest request) {
        Booking booking = bookingService.findById(request.getBookingId());
        boolean paymentSuccess = simulatePaymentProcessing(request);

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getServiceCost());
        payment.setCardNumber(maskCardNumber(request.getCardNumber()));
        payment.setCardholderName(request.getCardholderName());
        payment.setTransactionId(generateTransactionId());
        payment.setStatus(paymentSuccess ? Payment.Status.SUCCESS : Payment.Status.FAILED);

        // Update booking status based on payment success
        if (paymentSuccess) {
            booking.setStatus(Booking.Status.BOOKED);
            booking.setPaymentStatus(Booking.PaymentStatus.PAID);
        } else {
            booking.setPaymentStatus(Booking.PaymentStatus.FAILED);
        }
        bookingService.updateBooking(booking);

        return paymentRepository.save(payment);
    }

    /**
     * Simulates payment processing logic.
     * For demonstration purposes, validates card number length and CVV.
     *
     * @param request PaymentRequest
     * @return true if payment passes basic validation, false otherwise
     */
    private boolean simulatePaymentProcessing(PaymentRequest request) {
        return request.getCardNumber().length() >= 16 &&
                request.getCvv().length() == 3;
    }

    /**
     * Masks the card number to show only the last 4 digits.
     *
     * @param cardNumber Full card number
     * @return Masked card number in format "**** **** **** 1234"
     */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() < 4)
            return cardNumber;
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    /**
     * Generates a unique transaction ID for the payment.
     *
     * @return Transaction ID string in format "TXNXXXXXXXX"
     */
    private String generateTransactionId() {
        return "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Retrieves the Payment entity associated with a given booking.
     *
     * @param booking Booking entity
     * @return Payment entity
     * @throws RuntimeException if no payment is found for the booking
     */
    public Payment findByBooking(Booking booking) {
        return paymentRepository.findByBooking(booking)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    /**
     * Retrieves the Payment entity for a booking ID.
     *
     * @param bookingId ID of the booking
     * @return Payment entity, or null if no payment exists
     */
    public Payment findByBookingId(Long bookingId) {
        Booking booking = bookingService.findById(bookingId);
        if (booking == null) {
            return null;
        }
        return paymentRepository.findByBooking(booking).orElse(null);
    }
}
