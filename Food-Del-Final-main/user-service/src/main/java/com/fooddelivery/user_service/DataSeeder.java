package com.fooddelivery.user_service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedAdminUser();
        seedTestUsers();
    }

    private void seedAdminUser() {
        String adminEmail = "admin@fooddel.com";
        
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .name("System Administrator")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            
            userRepository.save(admin);
            log.info("✅ Default admin user created - Email: {}, Password: admin123", adminEmail);
        } else {
            log.info("ℹ️  Admin user already exists");
        }
    }

    private void seedTestUsers() {
        // Test Customer
        if (!userRepository.existsByEmail("customer@fooddel.com")) {
            User customer = User.builder()
                    .name("Customer User")
                    .email("customer@fooddel.com")
                    .password(passwordEncoder.encode("customer123"))
                    .phone("+1-555-1001")
                    .address("123 Test St, Test City")
                    .role(Role.CUSTOMER)
                    .build();
            userRepository.save(customer);
            log.info("✅ Test customer created - Email: customer@fooddel.com, Password: customer123");
        }

        // Test Restaurant Owner
        if (!userRepository.existsByEmail("owner@fooddel.com")) {
            User owner = User.builder()
                    .name("Restaurant Owner")
                    .email("owner@fooddel.com")
                    .password(passwordEncoder.encode("owner123"))
                    .phone("+1-555-2001")
                    .address("456 Business Ave, Test City")
                    .role(Role.OWNER)
                    .build();
            userRepository.save(owner);
            log.info("✅ Test owner created - Email: owner@fooddel.com, Password: owner123");
        }

        // Test Delivery Agent
        if (!userRepository.existsByEmail("agent@fooddel.com")) {
            User agent = User.builder()
                    .name("Delivery Agent")
                    .email("agent@fooddel.com")
                    .password(passwordEncoder.encode("agent123"))
                    .phone("+1-555-3001")
                    .address("789 Delivery Ln, Test City")
                    .role(Role.AGENT)
                    .build();
            userRepository.save(agent);
            log.info("✅ Test agent created - Email: agent@fooddel.com, Password: agent123");
        }

        // Additional customers
        String[] customerEmails = {
            "john.doe@email.com",
            "jane.smith@email.com",
            "mike.wilson@email.com"
        };
        
        String[] customerNames = {
            "John Doe",
            "Jane Smith",
            "Mike Wilson"
        };

        for (int i = 0; i < customerEmails.length; i++) {
            if (!userRepository.existsByEmail(customerEmails[i])) {
                User customer = User.builder()
                        .name(customerNames[i])
                        .email(customerEmails[i])
                        .password(passwordEncoder.encode("password123"))
                        .phone("+1-555-100" + (i + 2))
                        .address((100 + i) + " Customer St, Test City")
                        .role(Role.CUSTOMER)
                        .build();
                userRepository.save(customer);
                log.info("✅ Customer created - Email: {}", customerEmails[i]);
            }
        }
    }
}
