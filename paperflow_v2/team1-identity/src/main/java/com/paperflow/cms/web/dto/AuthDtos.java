package com.paperflow.cms.web.dto;

import java.util.UUID;

public class AuthDtos {

    public record RegisterRequest(
            String email,
            String password,
            String fullName,
            String affiliation,
            String country) {
    }

    public record RegisterResponse(
            UUID userId,
            String status,
            String message) {
    }

    public record LoginRequest(
            String email,
            String password) {
    }

    public record UpdateProfileRequest(
            String fullName,
            String affiliation,
            String country) {
    }

    public record UpdateProfileResponse(
            UUID userId,
            String status,
            String message) {
    }

    public record LoginResponse(
            String accessToken,
            String refreshToken,
            long expiresIn,
            UUID userId,
            String email,
            java.util.Set<String> roles,
            String fullName,
            String affiliation,
            String country) {
    }

    public record PasswordResetInitiateRequest(
            String email) {
    }

    public record PasswordResetInitiateResponse(
            String status,
            String message,
            String token) {
    }

    public record PasswordResetConfirmRequest(
            String token,
            String newPassword) {
    }

    public record GenericResponse(
            String status,
            String message) {
    }
}
