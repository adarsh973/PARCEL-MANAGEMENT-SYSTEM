/**
 * Author: Anurag Srivastav
 *
 * PaymentController handles all payment-related operations.
 *
 * This controller provides endpoints to:
 * - Get payment details by booking ID
 * - Process a new payment
 *
 * All responses include success status, relevant payment information, or error messages.
 */
package com.team.parcelPro.controller;

import com.team.parcelPro.dto.PaymentRequest;
import com.team.parcelPro.entity.Payment;
import com.team.parcelPro.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Get payment details for a specific booking
     * 
     * @param bookingId ID of the booking
     * @param token     Authorization token (optional)
     * @return Response with payment details or error message if not found
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getPaymentByBooking(@PathVariable Long bookingId,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Payment payment = paymentService.findByBookingId(bookingId);

            Map<String, Object> response = new HashMap<>();
            if (payment != null) {
                response.put("success", true);
                response.put("payment", payment);
            } else {
                response.put("success", false);
                response.put("message", "No payment found for this booking");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Process a new payment
     * 
     * @param request Payment request details (booking ID, amount, payment method,
     *                etc.)
     * @return Response with payment status, transaction ID, and other details
     */
    @PostMapping
    public ResponseEntity<?> processPayment(@Valid @RequestBody PaymentRequest request) {
        try {
            Payment payment = paymentService.processPayment(request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("paymentId", payment.getId());
            response.put("transactionId", payment.getTransactionId());
            response.put("bookingId", payment.getBooking().getId());
            response.put("amount", payment.getAmount());
            response.put("status", payment.getStatus());
            response.put("message",
                    !payment.getStatus().toString().equals("SUCCESS") ? "Payment successful" : "Payment failed");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
