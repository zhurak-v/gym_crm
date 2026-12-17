package com.zhurakv.gym_crm.models.dtos.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record GenerateTokenDto(
        @JsonProperty("sessionResult")
        @NotNull SessionResult sessionResult,
        @JsonProperty("issuedAt")
        @NotNull Instant issuedAt
) {}
