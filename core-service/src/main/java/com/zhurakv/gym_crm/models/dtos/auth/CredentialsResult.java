package com.zhurakv.gym_crm.models.dtos.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record CredentialsResult(
        @JsonProperty("username")
        @NotNull String username,
        @JsonProperty("password")
        @NotNull String password
) {}
