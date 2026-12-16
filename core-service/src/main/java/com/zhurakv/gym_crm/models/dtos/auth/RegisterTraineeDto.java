package com.zhurakv.gym_crm.models.dtos.auth;

import jakarta.validation.constraints.NotNull;

public record RegisterTraineeDto(
        @NotNull String firstName,
        @NotNull String lastName
) {}
