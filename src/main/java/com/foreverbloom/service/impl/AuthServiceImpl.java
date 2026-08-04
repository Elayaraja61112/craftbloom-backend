package com.foreverbloom.service.impl;

import com.foreverbloom.dto.auth.AuthResponse;
import com.foreverbloom.dto.auth.LoginRequest;
import com.foreverbloom.dto.auth.RegisterRequest;
import com.foreverbloom.dto.auth.UserResponse;
import com.foreverbloom.entity.Role;
import com.foreverbloom.entity.User;
import com.foreverbloom.entity.enums.RoleName;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.DuplicateResourceException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.RoleRepository;
import com.foreverbloom.repository.UserRepository;
import com.foreverbloom.security.CustomUserDetailsService;
import com.foreverbloom.security.JwtService;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.AuthService;
import com.foreverbloom.service.EmailService;
import com.foreverbloom.util.Constants;
import com.foreverbloom.util.DtoMapper;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final long PASSWORD_RESET_TOKEN_MINUTES = 30;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final SecurityUtils securityUtils;
    private final EmailService emailService;
    private final DtoMapper dtoMapper;

    @Value("${app.frontend-base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered: " + email);
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.ROLE_USER));

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .fullName(request.firstName() + " " + request.lastName())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .enabled(true)
                .roles(Set.of(userRole))
                .build();

        User saved = userRepository.save(user);
        emailService.sendRegistrationEmail(saved);
        return buildAuthResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found with email: " + email));

        return buildAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadRequestException("A refresh token is required");
        }

        String username;
        try {
            username = jwtService.extractUsername(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadRequestException("The refresh token is invalid or has expired");
        }

        User user = userRepository.findByEmail(username)
                .filter(User::isEnabled)
                .orElseThrow(() -> new BadRequestException("The refresh token is invalid or has expired"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        if (!jwtService.isRefreshTokenValid(refreshToken, userDetails)) {
            throw new BadRequestException("The refresh token is invalid or has expired");
        }

        return buildAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        return dtoMapper.toUserResponse(securityUtils.getCurrentUser());
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {
        userRepository.findByEmail(email.toLowerCase()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setPasswordResetToken(token);
            user.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(PASSWORD_RESET_TOKEN_MINUTES));
            userRepository.save(user);
            String resetLink = frontendBaseUrl + "/reset-password?token=" + token;
            emailService.sendPasswordResetEmail(user, resetLink);
        });
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByPasswordResetToken(token)
                .filter(u -> u.getPasswordResetTokenExpiry() != null)
                .filter(u -> u.getPasswordResetTokenExpiry().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BadRequestException("The reset token is invalid or has expired"));

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        return new AuthResponse(token, Constants.TOKEN_TYPE, jwtService.getExpirationMs(),
                refreshToken, dtoMapper.toUserResponse(user));
    }
}
