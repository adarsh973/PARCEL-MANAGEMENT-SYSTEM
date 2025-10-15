/**
 * @Author: Anurag Srivastav
 * 
 * Service class handling user-related business logic.
 * Supports user registration, login, and retrieval of user information.
 */
package com.team.parcelPro.service;

import com.team.parcelPro.entity.User;
import com.team.parcelPro.repository.UserRepository;
import com.team.parcelPro.dto.RegisterRequest;
import com.team.parcelPro.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Registers a new user in the system.
     * 
     * @param request RegisterRequest object containing name, email, password,
     *                address, and contact
     * @return Saved User entity
     * @throws RuntimeException if the email already exists in the system
     */
    public User register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAddress(request.getAddress());
        user.setContact(request.getContact());

        return userRepository.save(user);
    }

    /**
     * Authenticates a user and generates a JWT token.
     * 
     * @param email    User's email
     * @param password User's password
     * @return JWT token as String
     * @throws RuntimeException if credentials are invalid
     */
    public String login(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (!userOpt.isPresent() || !passwordEncoder.matches(password, userOpt.get().getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        User user = userOpt.get();
        return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    }

    /**
     * Finds a user by their email address.
     * 
     * @param email User's email
     * @return User entity
     * @throws RuntimeException if no user is found with the given email
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Finds a user by their ID.
     * 
     * @param id User ID
     * @return User entity
     * @throws RuntimeException if no user is found with the given ID
     */
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
