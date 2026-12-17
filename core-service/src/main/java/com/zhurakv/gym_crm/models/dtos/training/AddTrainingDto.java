package com.zhurakv.gym_crm.models.dtos.training;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record AddTrainingDto(
        @JsonProperty("traineeUsername")
        @NotNull @NotBlank String traineeUsername,
        @JsonProperty("trainerUsername")
        @NotNull @NotBlank String trainerUsername,
        @JsonProperty("name")
        @NotNull @NotBlank String name,
        @JsonProperty("date")
        @NotNull LocalDate date,
        @JsonProperty("durationMinutes")
        @NotNull @Positive Long durationMinutes
) {}
