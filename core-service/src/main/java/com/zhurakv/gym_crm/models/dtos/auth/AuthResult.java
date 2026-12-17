package com.zhurakv.gym_crm.models.dtos.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record AuthResult(
        @JsonProperty("accessToken")
        @NotNull String accessToken,
        @JsonProperty("refreshToken")
        @NotNull String refreshToken
) {}
