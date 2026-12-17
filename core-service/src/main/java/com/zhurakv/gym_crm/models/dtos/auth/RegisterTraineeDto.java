package com.zhurakv.gym_crm.models.dtos.auth;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record RegisterTraineeDto(
        @JsonUnwrapped
        @Valid
        @NotNull RegisterDto register
) {}
