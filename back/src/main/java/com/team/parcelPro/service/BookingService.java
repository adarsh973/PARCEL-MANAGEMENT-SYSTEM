/**
 * @Author: Abbas Zaidi
 * 
 * Service class implementing the business logic for booking operations.
 * Handles creating bookings, updating status, calculating service costs, 
 * tracking bookings, and retrieving bookings for customers and admin.
 */
package com.team.parcelPro.service;

import com.team.parcelPro.entity.Booking;
import com.team.parcelPro.entity.User;
import com.team.parcelPro.repository.BookingRepository;
import com.team.parcelPro.dto.BookingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    /**
     * Creates a new booking for a customer.
     *
     * @param request  BookingRequest containing booking details
     * @param customer User who is making the booking
     * @return Saved Booking entity
     */
    public Booking createBooking(BookingRequest request, User customer) {
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setReceiverName(request.getReceiverName());
        booking.setReceiverAddress(request.getReceiverAddress());
        booking.setReceiverPin(request.getReceiverPin());
        booking.setReceiverContact(request.getReceiverContact());
        booking.setParcelDescription(request.getParcelDescription());
        booking.setWeightInGrams(request.getWeightInGrams());
        booking.setDeliveryType(request.getDeliveryType());
        booking.setPackingPreference(request.getPackingPreference());

        if (request.getPickupTime() != null && !request.getPickupTime().isEmpty()) {
            booking.setPickupTime(LocalDateTime.parse(request.getPickupTime()));
        }
        if (request.getDropoffTime() != null && !request.getDropoffTime().isEmpty()) {
            booking.setDropoffTime(LocalDateTime.parse(request.getDropoffTime()));
        }

        BigDecimal cost = calculateServiceCost(request.getWeightInGrams(),
                request.getDeliveryType(),
                request.getPackingPreference(),
                false);
        booking.setServiceCost(cost);
        booking.setStatus(Booking.Status.NEW);
        booking.setBookingDate(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    /**
     * Creates a booking initiated by an officer (admin).
     * Adds an additional officer/admin fee to the service cost.
     *
     * @param request  BookingRequest containing booking details
     * @param customer User for whom the booking is created
     * @return Saved Booking entity with ASSIGNED status
     */
    public Booking createBookingByOfficer(BookingRequest request, User customer) {
        Booking booking = createBooking(request, customer);

        BigDecimal cost = calculateServiceCost(request.getWeightInGrams(),
                request.getDeliveryType(),
                request.getPackingPreference(),
                true);
        booking.setServiceCost(cost);
        booking.setStatus(Booking.Status.ASSIGNED);

        return bookingRepository.save(booking);
    }

    /**
     * Calculates the total service cost including base rate, weight charge,
     * delivery charge, packing charge, optional admin fee, and tax.
     *
     * @param weightInGrams     Parcel weight in grams
     * @param deliveryType      Delivery type (STANDARD, EXPRESS, SAME_DAY)
     * @param packingPreference Packing type (BASIC, PREMIUM)
     * @param isOfficerBooking  If booking is created by officer, adds admin fee
     * @return Total service cost as BigDecimal
     */
    private BigDecimal calculateServiceCost(Double weightInGrams, String deliveryType,
            String packingPreference, boolean isOfficerBooking) {
        double baseRate = 50.0;
        double weightCharge = 0.02 * weightInGrams;

        double deliveryCharge = 30.0;
        if ("EXPRESS".equals(deliveryType)) {
            deliveryCharge = 80.0;
        } else if ("SAME_DAY".equals(deliveryType)) {
            deliveryCharge = 150.0;
        }

        double packingCharge = 10.0;
        if ("PREMIUM".equals(packingPreference)) {
            packingCharge = 30.0;
        }

        double adminFee = isOfficerBooking ? 50.0 : 0.0;
        double taxRate = 0.05;

        double subtotal = baseRate + weightCharge + deliveryCharge + packingCharge + adminFee;
        double total = subtotal * (1 + taxRate);

        return BigDecimal.valueOf(total).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Finds a booking by its ID.
     *
     * @param id Booking ID
     * @return Booking entity or null if not found
     */
    public Booking findById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    /**
     * Retrieves all bookings for a specific customer.
     *
     * @param customer User entity
     * @return List of bookings
     */
    public List<Booking> findByCustomer(User customer) {
        return bookingRepository.findByCustomer(customer);
    }

    /**
     * Retrieves all bookings with pagination.
     *
     * @param pageable Pageable object
     * @return Page of Booking entities
     */
    public Page<Booking> findAll(Pageable pageable) {
        return bookingRepository.findAll(pageable);
    }

    /**
     * Updates the status of a booking.
     *
     * @param bookingId Booking ID
     * @param status    New status (e.g., NEW, DELIVERED, CANCELLED)
     * @return Updated Booking entity
     * @throws RuntimeException if status is invalid
     */
    public Booking updateStatus(Long bookingId, String status) {
        Booking booking = findById(bookingId);
        if (booking != null) {
            try {
                Booking.Status bookingStatus = Booking.Status.valueOf(status);
                booking.setStatus(bookingStatus);
                return bookingRepository.save(booking);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status);
            }
        }
        return null;
    }

    /**
     * Updates the pickup date/time for a booking.
     *
     * @param bookingId      Booking ID
     * @param pickupDateTime Pickup date in ISO_LOCAL_DATE_TIME format
     * @return Updated Booking entity
     */
    public Booking updatePickupDate(Long bookingId, String pickupDateTime) {
        Booking booking = findById(bookingId);
        if (booking != null) {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(pickupDateTime);
                booking.setPickupTime(dateTime);
                return bookingRepository.save(booking);
            } catch (Exception e) {
                throw new RuntimeException("Invalid date format: " + pickupDateTime);
            }
        }
        return null;
    }

    /**
     * Updates the dropoff date/time for a booking.
     *
     * @param bookingId       Booking ID
     * @param dropoffDateTime Dropoff date in ISO_LOCAL_DATE_TIME format
     * @return Updated Booking entity
     */
    public Booking updateDropoffDate(Long bookingId, String dropoffDateTime) {
        Booking booking = findById(bookingId);
        if (booking != null) {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(dropoffDateTime);
                booking.setDropoffTime(dateTime);
                return bookingRepository.save(booking);
            } catch (Exception e) {
                throw new RuntimeException("Invalid date format: " + dropoffDateTime);
            }
        }
        return null;
    }

    /**
     * Cancels a booking if it is not already delivered or cancelled.
     *
     * @param bookingId Booking ID
     * @return Updated Booking entity with CANCELLED status
     * @throws RuntimeException if booking cannot be cancelled
     */
    public Booking cancelBooking(Long bookingId) {
        Booking booking = findById(bookingId);
        if (booking != null && !booking.getStatus().equals(Booking.Status.CANCELLED)
                && !booking.getStatus().equals(Booking.Status.DELIVERED)) {
            booking.setStatus(Booking.Status.CANCELLED);
            booking.setCancelledDate(LocalDateTime.now());
            return bookingRepository.save(booking);
        }
        throw new RuntimeException("Booking cannot be cancelled");
    }

    /**
     * Retrieves bookings by status.
     *
     * @param status Booking status
     * @return List of bookings
     */
    public List<Booking> findByStatus(Booking.Status status) {
        return bookingRepository.findByStatus(status);
    }

    /**
     * Tracks a booking by its ID.
     *
     * @param bookingId Booking ID
     * @return Booking entity
     */
    public Booking trackBooking(Long bookingId) {
        return findById(bookingId);
    }

    /**
     * Updates an existing booking entity.
     *
     * @param booking Booking entity with updated fields
     * @return Updated Booking entity
     */
    public Booking updateBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    /**
     * Calculates the total service cost with detailed breakdown.
     *
     * @param deliveryType      Delivery type
     * @param packingPreference Packing type
     * @param weightInGrams     Parcel weight in grams
     * @return Map with baseRate, weightCost, deliveryCost, packingCost, tax,
     *         totalCost
     */
    public Map<String, Object> calculatePrice(String deliveryType, String packingPreference, Integer weightInGrams) {
        BigDecimal baseRate = new BigDecimal("50.00");
        BigDecimal weightCost = new BigDecimal(weightInGrams).multiply(new BigDecimal("0.02"));
        BigDecimal deliveryCost = getDeliveryCost(deliveryType);
        BigDecimal packingCost = getPackingCost(packingPreference);
        BigDecimal subtotal = baseRate.add(weightCost).add(deliveryCost).add(packingCost);
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.05"));
        BigDecimal totalCost = subtotal.add(tax);

        Map<String, Object> priceBreakdown = new HashMap<>();
        priceBreakdown.put("baseRate", baseRate);
        priceBreakdown.put("weightCost", weightCost);
        priceBreakdown.put("deliveryCost", deliveryCost);
        priceBreakdown.put("packingCost", packingCost);
        priceBreakdown.put("tax", tax);
        priceBreakdown.put("totalCost", totalCost);

        return priceBreakdown;
    }

    /** Helper to get delivery cost based on type */
    private BigDecimal getDeliveryCost(String deliveryType) {
        switch (deliveryType.toUpperCase()) {
            case "STANDARD":
                return new BigDecimal("30.00");
            case "EXPRESS":
                return new BigDecimal("80.00");
            case "SAME_DAY":
                return new BigDecimal("150.00");
            default:
                throw new IllegalArgumentException("Invalid delivery type: " + deliveryType);
        }
    }

    /** Helper to get packing cost based on preference */
    private BigDecimal getPackingCost(String packingPreference) {
        switch (packingPreference.toUpperCase()) {
            case "BASIC":
                return new BigDecimal("10.00");
            case "PREMIUM":
                return new BigDecimal("30.00");
            default:
                throw new IllegalArgumentException("Invalid packing preference: " + packingPreference);
        }
    }

    public Page<Booking> findByCustomerIdAndStatus(Long customerId, Booking.Status status, Pageable pageable) {
        return bookingRepository.findByCustomerIdAndStatus(customerId, status, pageable);
    }

    public Page<Booking> findAllOrderByDateDesc(Pageable pageable) {
        return bookingRepository.findAllByOrderByBookingDateDesc(pageable);
    }

    public List<Booking> findActiveBookingsByCustomer(User customer) {
        List<Booking.Status> excludedStatuses = Arrays.asList(Booking.Status.CANCELLED, Booking.Status.DELIVERED);
        return bookingRepository.findByCustomerAndStatusNotIn(customer, excludedStatuses);
    }

    public List<Booking> findDeliveredBookingsByCustomer(User customer) {
        return bookingRepository.findByCustomerAndStatus(customer, Booking.Status.DELIVERED);
    }

    public List<Booking> findByCustomerAndStatus(User customer, String status) {
        try {
            Booking.Status bookingStatus = Booking.Status.valueOf(status.toUpperCase());
            return bookingRepository.findByCustomerAndStatus(customer, bookingStatus);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
    }

    public List<Booking> findAllBookings() {
        return bookingRepository.findAll();
    }

    public Map<String, Object> findAllBookingsPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("bookingDate").descending());
        Page<Booking> bookingPage = bookingRepository.findAll(pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("bookings", bookingPage.getContent());
        result.put("totalPages", bookingPage.getTotalPages());
        result.put("totalElements", bookingPage.getTotalElements());

        return result;
    }
}
