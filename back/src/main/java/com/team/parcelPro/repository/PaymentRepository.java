/**
 * Author: Anurag Srivastav
 * 
 * Repository interface for Payment entity.
 * Provides methods to perform database operations on payments
 * such as finding payment by associated booking.
 */
package com.team.parcelPro.repository;

import com.team.parcelPro.entity.Payment;
import com.team.parcelPro.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Returns the payment associated with a specific booking, if present */
    Optional<Payment> findByBooking(Booking booking);
}
