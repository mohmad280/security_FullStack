package com.mahmudalam.userauth.init;

import com.mahmudalam.userauth.model.User;
import com.mahmudalam.userauth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password:admin123}")
    private String adminPassword;

    @Value("${admin.email:admin@localhost.com}")
    private String adminEmail;

    @Override
    public void run(String... args) throws Exception {
        try {
            String adminUsernameToLower = adminUsername.toLowerCase();

            // Check if admin user already exists
            if (!userRepository.existsByUsername(adminUsernameToLower)) {
                log.info("Admin user '{}' not found. Creating admin account...", adminUsernameToLower);

                User adminUser = User.builder()
                        .username(adminUsernameToLower)
                        .email(adminEmail.toLowerCase())
                        .password(passwordEncoder.encode(adminPassword))
                        .firstName("Admin")
                        .lastName("User")
                        .role(User.Role.ADMIN)
                        .status(User.Status.ACTIVE)
                        .build();

                userRepository.save(adminUser);
                log.info("Admin account created successfully with username: {}", adminUsernameToLower);
            } else {
                log.info("Admin user '{}' already exists. Skipping initialization.", adminUsernameToLower);
            }
        } catch (Exception e) {
            log.error("Error initializing admin account: {}", e.getMessage(), e);
            throw e;
        }
    }
}
