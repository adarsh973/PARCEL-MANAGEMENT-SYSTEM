/**
 * Author: Anurag Srivastav
 * 
 * User entity represents a system user including their personal information,
 * login credentials, contact details, and role (CUSTOMER or ADMIN).
 */
package com.team.parcelPro.entity;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Entity
@Table(name = "users")
public class User {

    /** Unique identifier for the user */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full name of the user */
    @NotBlank
    private String name;

    /** Email address of the user, must be unique */
    @Email
    @Column(unique = true)
    private String email;

    /** Password for login */
    @NotBlank
    private String password;

    /** Residential address of the user */
    private String address;

    /** Contact number of the user */
    private String contact;

    /** Role of the user: CUSTOMER or ADMIN */
    @Enumerated(EnumType.STRING)
    private Role role = Role.CUSTOMER;

    /** User roles */
    public enum Role {
        CUSTOMER, ADMIN,OFFICER
    }

    /** Default constructor */
    public User() {
    }

    /** Parameterized constructor */
    public User(String name, String email, String password, String address, String contact) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.address = address;
        this.contact = contact;
    }

    /** Returns the user ID */
    public Long getId() {
        return id;
    }

    /** Sets the user ID */
    public void setId(Long id) {
        this.id = id;
    }

    /** Returns the user's full name */
    public String getName() {
        return name;
    }

    /** Sets the user's full name */
    public void setName(String name) {
        this.name = name;
    }

    /** Returns the user's email */
    public String getEmail() {
        return email;
    }

    /** Sets the user's email */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Returns the user's password */
    public String getPassword() {
        return password;
    }

    /** Sets the user's password */
    public void setPassword(String password) {
        this.password = password;
    }

    /** Returns the user's address */
    public String getAddress() {
        return address;
    }

    /** Sets the user's address */
    public void setAddress(String address) {
        this.address = address;
    }

    /** Returns the user's contact number */
    public String getContact() {
        return contact;
    }

    /** Sets the user's contact number */
    public void setContact(String contact) {
        this.contact = contact;
    }

    /** Returns the user's role */
    public Role getRole() {
        return role;
    }

    /** Sets the user's role */
    public void setRole(Role role) {
        this.role = role;
    }
}
