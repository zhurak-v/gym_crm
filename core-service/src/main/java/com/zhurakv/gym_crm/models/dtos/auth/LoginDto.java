package com.zhurakv.gym_crm.models.dtos.auth;

import jakarta.validation.constraints.NotNull;

public record LoginDto(
        @NotNull String username,
        @NotNull String password
) {}