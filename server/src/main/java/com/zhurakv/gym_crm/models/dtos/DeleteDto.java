package com.zhurakv.gym_crm.models.dtos;

import jakarta.validation.constraints.NotNull;

public record DeleteDto(
        @NotNull Long id
) {}
