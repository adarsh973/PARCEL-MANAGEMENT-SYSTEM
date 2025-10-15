/**
 * Author: Anurag Srivastav
 * 
 * Repository interface for User entity.
 * Provides methods to perform database operations on users
 * such as finding by email or checking if an email already exists.
 */
package com.team.parcelPro.repository;

import com.team.parcelPro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Finds a user by their email address */
    Optional<User> findByEmail(String email);

    /** Checks if a user exists with the given email address */
    boolean existsByEmail(String email);
}
