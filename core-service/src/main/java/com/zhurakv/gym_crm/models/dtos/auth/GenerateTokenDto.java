package com.zhurakv.gym_crm.models.dtos.auth;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record GenerateTokenDto(
        @NotNull SessionResult sessionResult,
        @NotNull Instant issuedAt
) {}
