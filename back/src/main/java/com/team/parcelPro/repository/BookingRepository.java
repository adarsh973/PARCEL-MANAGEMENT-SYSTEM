/**
 * Author: Abbas Zaidi
 * 
 * Repository interface for Booking entity.
 * Provides methods to perform database operations on bookings
 * such as finding by customer, status, and pagination support.
 */
package com.team.parcelPro.repository;

import com.team.parcelPro.entity.Booking;
import com.team.parcelPro.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /** Returns all bookings of a specific customer */
    List<Booking> findByCustomer(User customer);

    /** Returns paginated bookings of a specific customer */
    Page<Booking> findByCustomer(User customer, Pageable pageable);

    /** Returns all bookings in paginated form */
    Page<Booking> findAll(Pageable pageable);

    /** Returns bookings filtered by status */
    List<Booking> findByStatus(Booking.Status status);

    /** Returns paginated bookings filtered by status */
    Page<Booking> findByStatus(Booking.Status status, Pageable pageable);

    /** Returns paginated bookings by customer ID and status */
    Page<Booking> findByCustomerIdAndStatus(Long customerId, Booking.Status status, Pageable pageable);

    /** Returns all bookings of a customer ordered by booking date descending */
    List<Booking> findByCustomerOrderByBookingDateDesc(User customer);

    /** Returns all bookings ordered by booking date descending (paginated) */
    Page<Booking> findAllByOrderByBookingDateDesc(Pageable pageable);

    /** Returns bookings of a customer excluding specific statuses */
    List<Booking> findByCustomerAndStatusNotIn(User customer, List<Booking.Status> statuses);

    /** Returns bookings of a customer filtered by status */
    List<Booking> findByCustomerAndStatus(User customer, Booking.Status status);
}
