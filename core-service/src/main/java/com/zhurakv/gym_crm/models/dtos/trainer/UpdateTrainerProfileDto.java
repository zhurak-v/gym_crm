package com.zhurakv.gym_crm.models.dtos.trainer;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record UpdateTrainerProfileDto(
        @JsonProperty("username")
        @NotNull @NotBlank String username,
        @JsonProperty("firstName")
        @NotNull @NotBlank String firstName,
        @JsonProperty("lastName")
        @NotNull @NotBlank String lastName,
        @JsonProperty("active")
        @NotNull Boolean active
) {}
