package com.zhurakv.gym_crm.models.dtos.trainee;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UpdateTraineeDto(
        @JsonProperty("username")
        @NotNull @NotBlank String username,
        @JsonProperty("firstName")
        @NotNull @NotBlank String firstName,
        @JsonProperty("lastName")
        @NotNull @NotBlank String lastName,
        @JsonProperty("dateOfBirth")
        LocalDate dateOfBirth,
        @JsonProperty("address")
        String address,
        @JsonProperty("active")
        @NotNull Boolean active
) {}
