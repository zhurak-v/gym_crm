package com.zhurakv.gym_crm.models.dtos.training;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record UpdateTrainingDto(
        @JsonProperty("id")
        @NotNull Long id,
        @JsonProperty("name")
        String name
) {}
