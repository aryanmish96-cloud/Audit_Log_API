package com.audit.logapi.config;

import com.audit.logapi.model.User;
import com.audit.logapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataInitializer — Seeds the database with sample users on startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User user1 = User.builder()
                    .name("Aryan Sharma")
                    .email("aryan@example.com")
                    .build();

            User user2 = User.builder()
                    .name("Priya Verma")
                    .email("priya@example.com")
                    .build();

            User user3 = User.builder()
                    .name("Rahul Singh")
                    .email("rahul@example.com")
                    .build();

            userRepository.save(user1);
            userRepository.save(user2);
            userRepository.save(user3);

            log.info("✅ Sample data loaded — 3 users seeded into the database.");
        } else {
            log.info("ℹ️ Database already has users, skipping seed.");
        }
    }
}
