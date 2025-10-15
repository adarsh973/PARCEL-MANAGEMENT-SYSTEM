/**
 * Author: Anurag Srivastav
 *
 * AdminController handles all booking-related operations for admin users.
 * 
 * This controller provides endpoints to:
 * - View all bookings with pagination and optional filters
 * - Create bookings on behalf of customers
 * - Update booking status
 * - Schedule pickup and dropoff dates
 * - Get detailed booking information
 * 
 * Only admin users should access this controller.
 */

package com.team.parcelPro.controller;

import com.team.parcelPro.dto.BookingRequest;
import com.team.parcelPro.entity.Booking;
import com.team.parcelPro.entity.User;
import com.team.parcelPro.service.BookingService;
import com.team.parcelPro.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/officer")
@CrossOrigin(origins = "*")
public class OfficerController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    /**
     * Get all bookings for admin with optional filters.
     * 
     * @param page       current page number for pagination
     * @param size       number of items per page
     * @param customerId optional customer ID filter
     * @param status     optional status filter
     * @return ResponseEntity containing paginated bookings list and success status
     */
    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String status) {
        try {
            Page<Booking> bookings;

            if (customerId != null && status != null) {
                bookings = bookingService.findByCustomerIdAndStatus(customerId,
                        Booking.Status.valueOf(status.toUpperCase()), PageRequest.of(page, size));
            } else {
                bookings = bookingService.findAllOrderByDateDesc(PageRequest.of(page, size));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("bookings", bookings.getContent());
            response.put("totalPages", bookings.getTotalPages());
            response.put("totalElements", bookings.getTotalElements());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Create a new booking for a customer by admin.
     * 
     * @param request    booking request details
     * @param customerId ID of the customer
     * @return ResponseEntity containing created booking details and success message
     */
    @PostMapping("/bookings")
    public ResponseEntity<?> createBookingByOfficer(@Valid @RequestBody BookingRequest request,
            @RequestParam Long customerId) {
        try {
            User customer = userService.findById(customerId);
            if (customer == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Customer not found");
                return ResponseEntity.badRequest().body(response);
            }

            Booking booking = bookingService.createBookingByOfficer(request, customer);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("bookingId", booking.getId());
            response.put("serviceCost", booking.getServiceCost());
            response.put("message", "Booking created successfully by officer");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update the status of a booking.
     * 
     * @param id     booking ID to update
     * @param status new status of booking
     * @return ResponseEntity containing updated booking details and success message
     */
    @PutMapping("/bookings/{id}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long id,
            @RequestParam String status) {
        try {
            Booking booking = bookingService.updateStatus(id, status.toUpperCase());

            if (booking == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Booking not found");
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Status updated successfully");
            response.put("booking", booking);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Schedule pickup and optional dropoff date for a booking.
     * 
     * @param id              booking ID to update
     * @param pickupDateTime  pickup date and time
     * @param dropoffDateTime optional dropoff date and time
     * @return ResponseEntity containing updated booking details and success message
     */
    @PutMapping("/bookings/{id}/pickup-schedule")
    public ResponseEntity<?> schedulePickup(@PathVariable Long id,
            @RequestParam String pickupDateTime,
            @RequestParam(required = false) String dropoffDateTime) {
        try {
            Booking booking = bookingService.updatePickupDate(id, pickupDateTime);

            if (booking == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Booking not found");
                return ResponseEntity.badRequest().body(response);
            }

            if (dropoffDateTime != null && !dropoffDateTime.isEmpty()) {
                booking = bookingService.updateDropoffDate(id, dropoffDateTime);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Pickup scheduled successfully");
            response.put("booking", booking);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get booking details by ID for admin.
     * 
     * @param id booking ID to retrieve
     * @return ResponseEntity containing booking information and success message
     */
    @GetMapping("/bookings/{id}")
    public ResponseEntity<?> getBookingForOfficer(@PathVariable Long id) {
        try {
            Booking booking = bookingService.findById(id);

            if (booking == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Booking not found");
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Object> bookingInfo = new HashMap<>();
            bookingInfo.put("bookingId", booking.getId());
            bookingInfo.put("customerName", booking.getCustomer().getName());
            bookingInfo.put("customerAddress", booking.getCustomer().getAddress());
            bookingInfo.put("receiverName", booking.getReceiverName());
            bookingInfo.put("receiverAddress", booking.getReceiverAddress());
            bookingInfo.put("bookingDate", booking.getBookingDate());
            bookingInfo.put("status", booking.getStatus());
            bookingInfo.put("pickupTime", booking.getPickupTime());
            bookingInfo.put("dropoffTime", booking.getDropoffTime());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("booking", bookingInfo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
