package com.zhurakv.gym_crm.models.dtos.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusDto(
        @JsonProperty("userId")
        @NotNull Long userId,
        @JsonProperty("status")
        @NotNull User.UserStatus status
) {}
