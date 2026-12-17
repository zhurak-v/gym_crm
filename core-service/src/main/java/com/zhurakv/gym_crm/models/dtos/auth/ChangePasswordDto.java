package com.zhurakv.gym_crm.models.dtos.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangePasswordDto(
        @JsonProperty("username")
        @NotNull @NotBlank String username,
        @JsonProperty("oldPassword")
        @NotNull @NotBlank @Size(min = 10, max = 10) String oldPassword,
        @JsonProperty("newPassword")
        @NotNull @NotBlank @Size(min = 10, max = 10) String newPassword
) {}
