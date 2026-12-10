package com.campus.CampusTechHub.config;

import com.campus.CampusTechHub.entity.Role;
import com.campus.CampusTechHub.entity.User;
import com.campus.CampusTechHub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializerConfig {

    @Bean
    public CommandLineRunner createDefaultAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.name}") String adminName,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword
    ) {
        return args -> {
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = new User(
                        null,
                        adminName,
                        adminEmail,
                        passwordEncoder.encode(adminPassword),
                        Role.ADMIN
                );

                userRepository.save(admin);
            }
        };
    }
}
