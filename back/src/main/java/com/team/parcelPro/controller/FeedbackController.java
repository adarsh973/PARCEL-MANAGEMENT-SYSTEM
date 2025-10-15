/**
 * Author: Abbas Zaidi
 *
 * FeedbackController handles all feedback-related operations for customers.
 *
 * This controller provides endpoints to:
 * - Submit feedback for a booking
 * - View all feedbacks (for authenticated users)
 * - View feedback for a specific booking
 *
 * All responses include success status, relevant feedback information, or error messages.
 */

package com.team.parcelPro.controller;

import com.team.parcelPro.entity.Feedback;
import com.team.parcelPro.entity.User;
import com.team.parcelPro.service.FeedbackService;
import com.team.parcelPro.service.UserService;
import com.team.parcelPro.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Utility method to extract logged-in user from JWT token
     * 
     * @param token Authorization token from request header
     * @return Logged-in user object
     */
    private User getUserFromToken(String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            throw new RuntimeException("Authorization token missing or invalid");
        }
        try {
            String email = jwtUtil.getEmailFromToken(token.substring(7));
            User user = userService.findByEmail(email);
            if (user == null) {
                throw new RuntimeException("User not found for given token");
            }
            return user;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            throw new RuntimeException("Token has expired", e);
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            throw new RuntimeException("Token is invalid", e);
        }
    }

    /**
     * Submit feedback for a booking
     * 
     * @param bookingId   ID of the booking
     * @param description Feedback description
     * @param rating      Rating value
     * @param token       Authorization token
     * @return Response with submitted feedback details or error message
     */
    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestParam Long bookingId,
            @RequestParam String description,
            @RequestParam Integer rating,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            User customer = getUserFromToken(token);
            Feedback feedback = feedbackService.submitFeedback(bookingId, description, rating, customer);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Feedback submitted successfully");
            response.put("feedback", feedback);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all feedbacks (for authenticated users)
     * 
     * @param token Authorization token
     * @return Response with list of feedbacks or error message
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllFeedbacks(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            getUserFromToken(token); // Only allow authenticated users

            List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("feedbacks", feedbacks);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get feedback for a specific booking
     * 
     * @param bookingId Booking ID
     * @param token     Authorization token
     * @return Response with feedback details or error message
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getFeedbackByBooking(@PathVariable Long bookingId,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            User customer = getUserFromToken(token);
            Feedback feedback = feedbackService.getFeedbackByBooking(bookingId, customer);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("feedback", feedback);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
