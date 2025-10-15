/**
 * @Author: Anurag Srivastav
 * 
 * DTO class for user login request.
 * Contains email and password for authentication.
 */
package com.team.parcelPro.dto;

import javax.validation.constraints.NotBlank;

public class LoginRequest {
    /** Email address for login */
    @NotBlank
    private String email;
    
    /** Password for authentication */
    @NotBlank
    private String password;
    
    /**
     * Default constructor
     */
    public LoginRequest() {}
    
    /** Gets email address */
    public String getEmail() { return email; }
    /** Sets email address */
    public void setEmail(String email) { this.email = email; }
    
    /** Gets password */
    public String getPassword() { return password; }
    /** Sets password */
    public void setPassword(String password) { this.password = password; }
}