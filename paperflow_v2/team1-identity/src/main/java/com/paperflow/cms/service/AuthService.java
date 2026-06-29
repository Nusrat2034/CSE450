package com.paperflow.cms.service;

import com.paperflow.cms.domain.TokenType;
import com.paperflow.cms.domain.User;
import com.paperflow.cms.domain.UserRole;
import com.paperflow.cms.domain.VerificationToken;
import com.paperflow.cms.repository.UserRepository;
import com.paperflow.cms.repository.VerificationTokenRepository;
import com.paperflow.identity.events.producers.UserCreatedProducer;
import com.paperflow.identity.events.producers.UserLifecycleProducer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final UserCreatedProducer userCreatedProducer;
    private final UserLifecycleProducer userLifecycleProducer;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository,
                       VerificationTokenRepository verificationTokenRepository,
                       UserCreatedProducer userCreatedProducer,
                       UserLifecycleProducer userLifecycleProducer) {
        this.userRepository = userRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.userCreatedProducer = userCreatedProducer;
        this.userLifecycleProducer = userLifecycleProducer;
    }

    public User registerUser(String email,
                             String password,
                             String fullName,
                             String affiliation,
                             String country) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setAffiliation(affiliation);
        user.setCountry(country);

        if (email.startsWith("chair")) {
            user.setRoles(Set.of(UserRole.CHAIR));
        } else if (email.startsWith("reviewer")) {
            user.setRoles(Set.of(UserRole.REVIEWER));
        } else {
            user.setRoles(Set.of(UserRole.AUTHOR));
        }

        user.setEmailVerified(true);
        User savedUser = userRepository.save(user);
        userCreatedProducer.sendUserCreatedEvent(
            savedUser.getId(),
            savedUser.getEmail(),
            savedUser.getFullName(),
            savedUser.getAffiliation()
        );
        return savedUser;
    }

    public User login(String email, String password) {
        return userRepository.findByEmail(email)
            .filter(u -> passwordEncoder.matches(password, u.getPassword()))
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    }

    public String generateAccessToken(User user) {
        return "mock-jwt-" + user.getId() + "-" + UUID.randomUUID();
    }

    public String generateRefreshToken(User user) {
        return "mock-rt-" + user.getId() + "-" + UUID.randomUUID();
    }

    public User updateProfile(UUID userId, String fullName, String affiliation, String country) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (fullName != null) user.setFullName(fullName);
        if (affiliation != null) user.setAffiliation(affiliation);
        if (country != null) user.setCountry(country);

        User savedUser = userRepository.save(user);
        userLifecycleProducer.publishUserUpdated(
            savedUser.getId(),
            savedUser.getEmail(),
            savedUser.getFullName(),
            savedUser.getAffiliation()
        );
        return savedUser;
    }

    @Transactional
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        // Delete dependent tokens first to avoid FK violations
        verificationTokenRepository.findByUser_IdAndType(userId, TokenType.VERIFICATION)
            .forEach(verificationTokenRepository::delete);
        verificationTokenRepository.findByUser_IdAndType(userId, TokenType.CHANGE_PASSWORD)
            .forEach(verificationTokenRepository::delete);
        userRepository.delete(user);
        userLifecycleProducer.publishUserDeleted(userId);
    }

    public VerificationToken createVerificationToken(User user, TokenType type, int expiryMinutes) {
        VerificationToken vt = new VerificationToken();
        vt.setUser(user);
        vt.setType(type);
        vt.setToken(UUID.randomUUID().toString());
        vt.setCreatedAt(Instant.now());
        vt.setExpiresAt(Instant.now().plus(expiryMinutes, ChronoUnit.MINUTES));
        return verificationTokenRepository.save(vt);
    }

    public void verifyEmail(String token) {
        VerificationToken vt = verificationTokenRepository.findByToken(token)
            .filter(t -> t.getType() == TokenType.VERIFICATION)
            .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));

        if (vt.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Verification token expired");
        }

        User user = vt.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);
        verificationTokenRepository.delete(vt);
    }

    public VerificationToken initiatePasswordReset(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return createVerificationToken(user, TokenType.CHANGE_PASSWORD, 60);
    }

    public void confirmPasswordReset(String token, String newPassword) {
        VerificationToken vt = verificationTokenRepository.findByToken(token)
            .filter(t -> t.getType() == TokenType.CHANGE_PASSWORD)
            .orElseThrow(() -> new IllegalArgumentException("Invalid reset token"));

        if (vt.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Reset token expired");
        }

        User user = vt.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        verificationTokenRepository.delete(vt);
    }
}
