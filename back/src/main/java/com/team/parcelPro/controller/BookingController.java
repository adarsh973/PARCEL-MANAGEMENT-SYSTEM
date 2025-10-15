/**
 * @Author: Abbas Zaidi
 * REST controller for handling booking-related endpoints.
 * Supports creation, retrieval, update, tracking, price calculation, and cancellation of bookings.
 */
package com.team.parcelPro.controller;

import com.team.parcelPro.dto.BookingRequest;
import com.team.parcelPro.entity.Booking;
import com.team.parcelPro.entity.User;
import com.team.parcelPro.service.BookingService;
import com.team.parcelPro.service.UserService;
import com.team.parcelPro.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Utility method to extract logged-in user from JWT token.
     *
     * @param token JWT token from Authorization header
     * @return User entity associated with the token
     * @throws RuntimeException if token is missing, invalid, or user not found
     */
    private User getUserFromToken(String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            throw new RuntimeException("Authorization token missing or invalid");
        }
        String email = jwtUtil.getEmailFromToken(token.substring(7));
        User customer = userService.findByEmail(email);
        if (customer == null) {
            throw new RuntimeException("User not found for given token");
        }
        return customer;
    }

    /**
     * Creates a new booking for the authenticated user.
     *
     * @param request BookingRequest object containing booking details
     * @param token   Authorization header containing JWT token
     * @return ResponseEntity with success/failure and booking details
     */
    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequest request,
            @RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            Booking booking = bookingService.createBooking(request, customer);

            response.put("success", true);
            response.put("bookingId", booking.getId());
            response.put("serviceCost", booking.getServiceCost());
            response.put("message", "Booking created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Retrieves a booking by its ID.
     *
     * @param id    Booking ID
     * @param token Authorization header containing JWT token
     * @return ResponseEntity with booking details if authorized
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id,
            @RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            Booking booking = bookingService.findById(id);

            if (booking == null ||
                    (!customer.getRole().toString().equalsIgnoreCase("ADMIN")
                            && !customer.getRole().toString().equalsIgnoreCase("OFFICER")
                            && !booking.getCustomer().getId().equals(customer.getId()))) {

                response.put("success", false);
                response.put("message", "Access denied or booking not found");
                return ResponseEntity.status(403).body(response);
            }

            response.put("success", true);
            response.put("booking", booking);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Retrieves all bookings of the authenticated user with optional status filter.
     *
     * @param token  Authorization header containing JWT token
     * @param page   Page number for pagination (default 0)
     * @param size   Page size for pagination (default 10)
     * @param status Optional status filter
     * @return ResponseEntity with list of bookings
     */
    @GetMapping("/my-bookings")
    public ResponseEntity<?> getMyBookings(@RequestHeader(value = "Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            List<Booking> bookings = (status != null && !status.isEmpty())
                    ? bookingService.findByCustomerAndStatus(customer, status)
                    : bookingService.findByCustomer(customer);

            response.put("success", true);
            response.put("bookings", bookings);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Retrieves active (non-delivered, non-cancelled) bookings of the authenticated
     * user.
     *
     * @param token Authorization header containing JWT token
     * @return ResponseEntity with list of active bookings
     */
    @GetMapping("/my-active-bookings")
    public ResponseEntity<?> getMyActiveBookings(@RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            List<Booking> bookings = bookingService.findActiveBookingsByCustomer(customer);

            response.put("success", true);
            response.put("bookings", bookings);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Retrieves delivered bookings of the authenticated user.
     *
     * @param token Authorization header containing JWT token
     * @return ResponseEntity with list of delivered bookings
     */
    @GetMapping("/my-delivered-bookings")
    public ResponseEntity<?> getMyDeliveredBookings(@RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            List<Booking> bookings = bookingService.findDeliveredBookingsByCustomer(customer);

            response.put("success", true);
            response.put("bookings", bookings);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Retrieves all bookings for admin with pagination.
     *
     * @param token Authorization header containing JWT token
     * @param page  Page number (default 0)
     * @param size  Page size (default 10)
     * @return ResponseEntity with paginated bookings
     */
    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllBookingsForAdmin(@RequestHeader(value = "Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUserFromToken(token);
            String role = user.getRole().toString();

            if (!role.equalsIgnoreCase("ADMIN") && !role.equalsIgnoreCase("OFFICER")) {
                response.put("success", false);
                response.put("message", "Admin access only");
                return ResponseEntity.status(403).body(response);
            }


            Map<String, Object> result = bookingService.findAllBookingsPaginated(page, size);
            response.put("success", true);
            response.put("bookings", result.get("bookings"));
            response.put("totalPages", result.get("totalPages"));
            response.put("totalElements", result.get("totalElements"));
            response.put("currentPage", page);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Calculates service cost for a parcel based on delivery type, packing, and
     * weight.
     *
     * @param deliveryType      Type of delivery (STANDARD, EXPRESS, SAME_DAY)
     * @param packingPreference Packing type (BASIC, PREMIUM)
     * @param weightInGrams     Parcel weight in grams
     * @return ResponseEntity with price breakdown
     */
    @GetMapping("/calculate-price")
    public ResponseEntity<?> calculatePrice(
            @RequestParam String deliveryType,
            @RequestParam String packingPreference,
            @RequestParam Integer weightInGrams) {
        Map<String, Object> response = new HashMap<>();
        try {

            Map<String, Object> priceBreakdown = bookingService.calculatePrice(deliveryType, packingPreference,
                    weightInGrams);

            response.put("success", true);
            response.put("priceBreakdown", priceBreakdown);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Tracks a booking by its ID.
     *
     * @param bookingId Booking ID
     * @param token     Authorization header containing JWT token
     * @return ResponseEntity with booking tracking information
     */
    @GetMapping("/track/{bookingId}")
    public ResponseEntity<?> trackBooking(@PathVariable Long bookingId,
            @RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            Booking booking = bookingService.trackBooking(bookingId);

            if (booking == null ||
                    (!customer.getRole().toString().equalsIgnoreCase("ADMIN")
                            && !customer.getRole().toString().equalsIgnoreCase("OFFICER")
                            && !booking.getCustomer().getId().equals(customer.getId()))) {

                response.put("success", false);
                response.put("message", "Access denied or booking not found");
                return ResponseEntity.status(403).body(response);
            }


            Map<String, Object> trackingInfo = new HashMap<>();
            trackingInfo.put("bookingId", booking.getId());
            trackingInfo.put("receiverName", booking.getReceiverName());
            trackingInfo.put("receiverAddress", booking.getReceiverAddress());
            trackingInfo.put("bookingDate", booking.getBookingDate());
            trackingInfo.put("status", booking.getStatus());
            trackingInfo.put("customerName", booking.getCustomer().getName());
            trackingInfo.put("customerAddress", booking.getCustomer().getAddress());

            response.put("success", true);
            response.put("tracking", trackingInfo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Updates a booking for the authenticated user.
     *
     * @param id         Booking ID
     * @param updateData Map containing fields to update
     * @param token      Authorization header containing JWT token
     * @return ResponseEntity with updated booking
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable Long id,
            @RequestBody Map<String, Object> updateData,
            @RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            Booking booking = bookingService.findById(id);

            if (booking == null || !booking.getCustomer().getId().equals(customer.getId())) {
                response.put("success", false);
                response.put("message", "Access denied or booking not found");
                return ResponseEntity.status(403).body(response);
            }

            if (updateData.containsKey("receiverName"))
                booking.setReceiverName((String) updateData.get("receiverName"));
            if (updateData.containsKey("receiverAddress"))
                booking.setReceiverAddress((String) updateData.get("receiverAddress"));
            if (updateData.containsKey("receiverPin"))
                booking.setReceiverPin((String) updateData.get("receiverPin"));
            if (updateData.containsKey("receiverContact"))
                booking.setReceiverContact((String) updateData.get("receiverContact"));
            if (updateData.containsKey("parcelDescription"))
                booking.setParcelDescription((String) updateData.get("parcelDescription"));

            Booking updatedBooking = bookingService.updateBooking(booking);

            response.put("success", true);
            response.put("message", "Booking updated successfully");
            response.put("booking", updatedBooking);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Updates the status of a booking (Admin only).
     *
     * @param id         Booking ID
     * @param statusData Map containing "status" key
     * @param token      Authorization header containing JWT token
     * @return ResponseEntity with updated booking status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long id,
            @RequestBody Map<String, String> statusData,
            @RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUserFromToken(token);
            if (!user.getRole().toString().equalsIgnoreCase("ADMIN") && !user.getRole().toString().equalsIgnoreCase("OFFICER")) {
                response.put("success", false);
                response.put("message", "Admin access only");
                return ResponseEntity.status(403).body(response);
            }

            String status = statusData.get("status");
            Booking updatedBooking = bookingService.updateStatus(id, status);

            if (updatedBooking == null) {
                response.put("success", false);
                response.put("message", "Booking not found");
                return ResponseEntity.badRequest().body(response);
            }

            response.put("success", true);
            response.put("message", "Booking status updated successfully");
            response.put("booking", updatedBooking);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Cancels a booking for the authenticated user.
     *
     * @param id    Booking ID
     * @param token Authorization header containing JWT token
     * @return ResponseEntity with cancellation confirmation
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id,
            @RequestHeader(value = "Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            User customer = getUserFromToken(token);
            Booking booking = bookingService.findById(id);

            if (booking == null || !booking.getCustomer().getId().equals(customer.getId())) {
                response.put("success", false);
                response.put("message", "Access denied or booking not found");
                return ResponseEntity.status(403).body(response);
            }

            bookingService.cancelBooking(id);

            response.put("success", true);
            response.put("message", "Booking cancelled successfully");
            response.put("bookingId", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
