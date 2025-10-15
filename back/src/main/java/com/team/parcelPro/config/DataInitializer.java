package com.team.parcelPro.config;

import com.team.parcelPro.entity.User;
import com.team.parcelPro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByEmail("admin@parcel.com")) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@parcel.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            admin.setAddress("Admin Office");
            admin.setContact("1234567890");
            userRepository.save(admin);
        }

        if (!userRepository.existsByEmail("officer@parcel.com")) {
            User officer = new User();
            officer.setName("Officer");
            officer.setEmail("officer@parcel.com");
            officer.setPassword(passwordEncoder.encode("officer123"));
            officer.setRole(User.Role.OFFICER);
            officer.setAddress("On Site Office");
            officer.setContact("1234567890");
            userRepository.save(officer);
        }

        if (!userRepository.existsByEmail("customer@test.com")) {
            User customer = new User();
            customer.setName("Test Customer");
            customer.setEmail("customer@test.com");
            customer.setPassword(passwordEncoder.encode("customer123"));
            customer.setRole(User.Role.CUSTOMER);
            customer.setAddress("123 Test Street");
            customer.setContact("5555555555");
            userRepository.save(customer);
        }

    }

}