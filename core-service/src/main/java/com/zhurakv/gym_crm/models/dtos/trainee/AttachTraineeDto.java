package com.zhurakv.gym_crm.models.dtos.trainee;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record AttachTraineeDto(
        @JsonProperty("userId")
        @NotNull Long userId
) {}
