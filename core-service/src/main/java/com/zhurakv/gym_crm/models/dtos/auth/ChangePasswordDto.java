package com.zhurakv.gym_crm.models.dtos.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangePasswordDto(
        @NotNull Long userId,
        @NotNull @NotBlank @Size(min = 10, max = 10) String oldPassword,
        @NotNull @NotBlank @Size(min = 10, max = 10) String newPassword
) {}
