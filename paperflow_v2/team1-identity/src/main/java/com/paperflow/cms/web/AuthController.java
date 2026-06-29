package com.paperflow.cms.web;

import com.paperflow.cms.domain.User;
import com.paperflow.cms.domain.VerificationToken;
import com.paperflow.cms.service.AuthService;
import com.paperflow.cms.web.dto.AuthDtos;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/paperflow/v1")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<AuthDtos.RegisterResponse> register(
        @RequestBody AuthDtos.RegisterRequest request
    ) {
        User user = authService.registerUser(
            request.email(),
            request.password(),
            request.fullName(),
            request.affiliation(),
            request.country()
        );
        return ResponseEntity.ok(
            new AuthDtos.RegisterResponse(
                user.getId(),
                "PENDING_VERIFICATION",
                "Verification email sent."
            )
        );
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AuthDtos.LoginResponse> login(
        @RequestBody AuthDtos.LoginRequest request
    ) {
        User user = authService.login(request.email(), request.password());
        String access = authService.generateAccessToken(user);
        String refresh = authService.generateRefreshToken(user);
        Set<String> roleNames = user.getRoles().stream()
            .map(Enum::name)
            .collect(java.util.stream.Collectors.toSet());
        return ResponseEntity.ok(
            new AuthDtos.LoginResponse(
                access,
                refresh,
                3600,
                user.getId(),
                user.getEmail(),
                roleNames,
                user.getFullName(),
                user.getAffiliation(),
                user.getCountry()
            )
        );
    }

    @PutMapping("/auth/profile")
    public ResponseEntity<AuthDtos.UpdateProfileResponse> updateProfile(
        @RequestParam("userId") UUID userId,
        @RequestBody AuthDtos.UpdateProfileRequest request
    ) {
        authService.updateProfile(userId, request.fullName(), request.affiliation(), request.country());
        return ResponseEntity.ok(
            new AuthDtos.UpdateProfileResponse(userId, "SUCCESS", "Profile updated successfully.")
        );
    }

    @DeleteMapping("/auth/users/{userId}")
    public ResponseEntity<AuthDtos.GenericResponse> deleteUser(@PathVariable("userId") UUID userId) {
        authService.deleteUser(userId);
        return ResponseEntity.ok(
            new AuthDtos.GenericResponse("SUCCESS", "User deleted; replicas will be notified.")
        );
    }

    @PostMapping("/auth/verify-email")
    public ResponseEntity<AuthDtos.GenericResponse> verifyEmail(
        @RequestParam("token") String token
    ) {
        authService.verifyEmail(token);
        return ResponseEntity.ok(
            new AuthDtos.GenericResponse("SUCCESS", "Email verified.")
        );
    }

    @PostMapping("/auth/password-reset/initiate")
    public ResponseEntity<AuthDtos.PasswordResetInitiateResponse> initiatePasswordReset(
        @RequestBody AuthDtos.PasswordResetInitiateRequest request
    ) {
        VerificationToken token = authService.initiatePasswordReset(request.email());
        return ResponseEntity.ok(
            new AuthDtos.PasswordResetInitiateResponse("PENDING", "Reset token issued.", token.getToken())
        );
    }

    @PostMapping("/auth/password-reset/confirm")
    public ResponseEntity<AuthDtos.GenericResponse> confirmPasswordReset(
        @RequestBody AuthDtos.PasswordResetConfirmRequest request
    ) {
        authService.confirmPasswordReset(request.token(), request.newPassword());
        return ResponseEntity.ok(
            new AuthDtos.GenericResponse("SUCCESS", "Password updated.")
        );
    }
}
