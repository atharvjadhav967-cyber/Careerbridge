package com.careerbridge.config;

import com.careerbridge.entity.Role;
import com.careerbridge.entity.User;
import com.careerbridge.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin account on startup if it doesn't exist. */
@Component
@Slf4j
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public DataSeeder(UserRepository users, PasswordEncoder encoder,
                      @Value("${app.admin.email}") String email,
                      @Value("${app.admin.password}") String password) {
        this.users = users; this.encoder = encoder; this.email = email; this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByEmail(email.toLowerCase())) {
            User admin = new User();
            admin.setEmail(email.toLowerCase());
            admin.setPasswordHash(encoder.encode(password));
            admin.setRole(Role.ADMIN);
            users.save(admin);
            log.info("Seeded admin user {}", email);
        }
    }
}
