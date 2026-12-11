package com.zhurakv.gym_crm.models.dtos.user;

import jakarta.validation.constraints.NotNull;

public record FindUsersDto(
        @NotNull String username
) {}
