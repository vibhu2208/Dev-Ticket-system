package com.ticketing.config;

import com.ticketing.model.Role;
import com.ticketing.model.User;
import com.ticketing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password("admin123")
                    .fullName("System Administrator")
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
            log.info("Default admin user created: admin/admin123");
        }

        // Create default support agent if not exists
        if (!userRepository.existsByUsername("agent")) {
            User agent = User.builder()
                    .username("agent")
                    .email("agent@example.com")
                    .password("agent123")
                    .fullName("Support Agent")
                    .role(Role.SUPPORT_AGENT)
                    .active(true)
                    .build();
            userRepository.save(agent);
            log.info("Default support agent created: agent/agent123");
        }

        // Create default user if not exists
        if (!userRepository.existsByUsername("user")) {
            User user = User.builder()
                    .username("user")
                    .email("user@example.com")
                    .password("user123")
                    .fullName("Regular User")
                    .role(Role.USER)
                    .active(true)
                    .build();
            userRepository.save(user);
            log.info("Default user created: user/user123");
        }
    }
}