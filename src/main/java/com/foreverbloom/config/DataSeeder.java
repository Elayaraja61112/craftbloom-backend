package com.foreverbloom.config;

import com.foreverbloom.entity.Role;
import com.foreverbloom.entity.User;
import com.foreverbloom.entity.enums.RoleName;
import com.foreverbloom.repository.RoleRepository;
import com.foreverbloom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Seeds the baseline reference data on first boot: the application roles and,
 * only when configured, an initial administrator account. Idempotent — safe to
 * run on every startup.
 *
 * <p>The admin account is created exclusively from the {@code ADMIN_EMAIL} and
 * {@code ADMIN_PASSWORD} environment variables. There is no default password:
 * seeding is skipped (with a warning) when either value is missing or the
 * password is weak. The password is never logged.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final int MIN_ADMIN_PASSWORD_LENGTH = 8;
    private static final Set<String> REJECTED_DEFAULT_PASSWORDS = Set.of(
            "admin1234", "password", "password123", "admin", "changeme",
            "12345678", "123456789", "1234567890");

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedAdminUser();
    }

    private void seedRoles() {
        for (RoleName name : RoleName.values()) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(Role.builder().name(name).build());
                log.info("Seeded role {}", name);
            }
        }
    }

    private void seedAdminUser() {
        String adminEmail = System.getenv("ADMIN_EMAIL");
        String adminPassword = System.getenv("ADMIN_PASSWORD");
        if (isBlank(adminEmail) || isBlank(adminPassword)) {
            log.warn("Skipping admin seeding: ADMIN_EMAIL / ADMIN_PASSWORD are not set. "
                    + "Set both on first boot to create the administrator account.");
            return;
        }
        if (adminPassword.length() < MIN_ADMIN_PASSWORD_LENGTH) {
            log.warn("Skipping admin seeding: ADMIN_PASSWORD must be at least {} characters.",
                    MIN_ADMIN_PASSWORD_LENGTH);
            return;
        }
        if (REJECTED_DEFAULT_PASSWORDS.contains(adminPassword.toLowerCase())) {
            log.warn("Skipping admin seeding: ADMIN_PASSWORD is a known weak/default value. "
                    + "Choose a unique strong password.");
            return;
        }

        String email = adminEmail.trim().toLowerCase();
        if (userRepository.existsByRolesName(RoleName.ROLE_ADMIN) || userRepository.existsByEmail(email)) {
            return;
        }
        roleRepository.findByName(RoleName.ROLE_ADMIN).ifPresent(adminRole -> {
            User admin = User.builder()
                    .firstName("ForeverBloom")
                    .lastName("Admin")
                    .fullName("ForeverBloom Admin")
                    .email(email)
                    .password(passwordEncoder.encode(adminPassword))
                    .phone("0000000000")
                    .enabled(true)
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
            log.info("Seeded default admin user {}", email);
        });
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
