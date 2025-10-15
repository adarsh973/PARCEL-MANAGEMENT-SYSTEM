/**
 * Author: Anurag Srivastav
 *
 * AuthController handles all authentication-related operations such as user registration and login.
 *
 * This controller provides endpoints to:
 * - Register a new user in the system
 * - Authenticate existing users and generate JWT tokens
 *
 * All responses include success status and relevant user information or error messages.
 */
package com.team.parcelPro.controller;

import com.team.parcelPro.dto.LoginRequest;
import com.team.parcelPro.dto.RegisterRequest;
import com.team.parcelPro.entity.User;
import com.team.parcelPro.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    /** Service for user-related operations like register and login */
    @Autowired
    private UserService userService;

    /**
     * Registers a new user in the system.
     *
     * @param request Registration details (name, email, password, address, contact)
     * @return ResponseEntity with success status, user ID, name, email or error
     *         message
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.register(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Registration successful");
            response.put("customerId", user.getId());
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Authenticates a user and generates a JWT token for session management.
     *
     * @param request Login credentials (email and password)
     * @return ResponseEntity with success status, JWT token, user details or error
     *         message
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            String token = userService.login(request.getEmail(), request.getPassword());
            User user = userService.findByEmail(request.getEmail());

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("name", user.getName());
            userInfo.put("email", user.getEmail());
            userInfo.put("role", user.getRole().name());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("token", token);
            response.put("user", userInfo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
