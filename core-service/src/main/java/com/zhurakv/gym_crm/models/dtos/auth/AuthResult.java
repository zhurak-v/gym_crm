package com.zhurakv.gym_crm.models.dtos.auth;

import jakarta.validation.constraints.NotNull;

public record AuthResult(
        @NotNull String accessToken,
        @NotNull String refreshToken
) {}
