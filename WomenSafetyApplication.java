package com.womensafety;

import com.womensafety.model.Admin;
import com.womensafety.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Entry point for the Women Safety & Emergency Alert System backend.
 * On startup, ensures a default admin account exists so the Admin Panel
 * can be accessed immediately after setup.
 */
@SpringBootApplication
public class WomenSafetyApplication {

    public static void main(String[] args) {
        SpringApplication.run(WomenSafetyApplication.class, args);
    }

    @Bean
    CommandLineRunner initDefaultAdmin(AdminRepository adminRepository,
                                        PasswordEncoder passwordEncoder,
                                        @Value("${admin.default.username}") String defaultUsername,
                                        @Value("${admin.default.password}") String defaultPassword) {
        return args -> {
            if (adminRepository.findByUsername(defaultUsername).isEmpty()) {
                Admin admin = new Admin();
                admin.setUsername(defaultUsername);
                admin.setPassword(passwordEncoder.encode(defaultPassword));
                adminRepository.save(admin);
                System.out.println("Default admin created -> username: " + defaultUsername
                        + " | password: " + defaultPassword);
            }
        };
    }
}
