package com.zhurakv.gym_crm.models.dtos.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record ChangeActivityDto(
        @JsonProperty("username")
        @NotNull @NotBlank String username,
        @JsonProperty("active")
        @NotNull Boolean active
) {}
