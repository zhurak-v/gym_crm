package com.zhurakv.gym_crm.models.dtos.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record CreateSessionDto(
        @JsonProperty("userId")
        @NotNull Long userId
) {}
