package com.zhurakv.gym_crm.models.auth;

import jakarta.validation.constraints.NotNull;

public record GeneratedPassword(
        @NotNull String raw,
        @NotNull String hashed
) {}