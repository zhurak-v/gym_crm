package com.zhurakv.gym_crm.models.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record DeleteDto(
        @JsonProperty("id")
        @NotNull Long id
) {}
