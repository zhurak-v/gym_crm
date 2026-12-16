package com.zhurakv.gym_crm.models.auth;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TokenSubject(
        @NotNull Long userId,
        @NotNull Long sessionId,
        @NotNull Instant issuedAt
) {}