/**
 * @Author: Anurag Srivastav
 * 
 * DTO class for user registration request.
 * Contains all required fields for creating new user account.
 */
package com.team.parcelPro.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class RegisterRequest {
    /** Full name of the user */
    @NotBlank
    private String name;
    
    /** Email address for login */
    @Email
    @NotBlank
    private String email;
    
    /** Password for account */
    @NotBlank
    private String password;
    
    /** Physical address of user */
    private String address;
    
    /** Contact number */
    private String contact;
    
    /**
     * Default constructor
     */
    public RegisterRequest() {}
    
    /** Gets user name */
    public String getName() { return name; }
    /** Sets user name */
    public void setName(String name) { this.name = name; }
    
    /** Gets email address */
    public String getEmail() { return email; }
    /** Sets email address */
    public void setEmail(String email) { this.email = email; }
    
    /** Gets password */
    public String getPassword() { return password; }
    /** Sets password */
    public void setPassword(String password) { this.password = password; }
    
    /** Gets address */
    public String getAddress() { return address; }
    /** Sets address */
    public void setAddress(String address) { this.address = address; }
    
    /** Gets contact number */
    public String getContact() { return contact; }
    /** Sets contact number */
    public void setContact(String contact) { this.contact = contact; }
}