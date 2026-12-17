package com.zhurakv.gym_crm.models.dtos.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record FindUsersDto(
        @JsonProperty("username")
        @NotNull String username
) {}
