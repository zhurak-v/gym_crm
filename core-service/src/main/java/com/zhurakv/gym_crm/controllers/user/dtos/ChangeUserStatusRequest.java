package com.zhurakv.gym_crm.controllers.user.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChangeUserStatusRequest(
        @JsonProperty("username")
        @NotBlank String username,
        @JsonProperty("status")
        @NotNull User.UserStatus status
) {}
