package com.smartcourier.auth.config;

import com.smartcourier.auth.entity.Role;
import com.smartcourier.auth.entity.User;
import com.smartcourier.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner authSeedData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByEmailIgnoreCase("admin@smartcourier.com").isEmpty()) {
                userRepository.save(User.builder()
                        .fullName("System Admin")
                        .email("admin@smartcourier.com")
                        .password(passwordEncoder.encode("Admin@123"))
                        .role(Role.ADMIN)
                        .active(true)
                        .build());
            }

            if (userRepository.findByEmailIgnoreCase("customer@smartcourier.com").isEmpty()) {
                userRepository.save(User.builder()
                        .fullName("Demo Customer")
                        .email("customer@smartcourier.com")
                        .password(passwordEncoder.encode("Customer@123"))
                        .role(Role.CUSTOMER)
                        .active(true)
                        .build());
            }
        };
    }
}
