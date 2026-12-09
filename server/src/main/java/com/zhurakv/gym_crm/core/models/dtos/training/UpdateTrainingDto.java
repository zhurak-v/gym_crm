package com.zhurakv.gym_crm.core.models.dtos.training;

import jakarta.validation.constraints.NotNull;

public record UpdateTrainingDto(
        @NotNull Long id,
        String name
) {}
