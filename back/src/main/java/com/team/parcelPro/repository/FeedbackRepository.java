/**
 * Author: Abbas Zaidi
 * 
 * Repository interface for Feedback entity.
 * Provides methods to perform database operations on feedbacks
 * such as finding feedback by associated booking.
 */
package com.team.parcelPro.repository;

import com.team.parcelPro.entity.Booking;
import com.team.parcelPro.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    /** Returns the feedback associated with a specific booking */
    Feedback findByBooking(Booking booking);
}
