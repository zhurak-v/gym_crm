package com.zhurakv.gym_crm.models.dtos.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record RegisterTrainerDto(
        @JsonUnwrapped
        @Valid
        @NotNull RegisterDto register,

        @JsonProperty("specializations")
        @NotNull Set<Specialization> specializations,

        @JsonProperty("audiences")
        @NotNull Set<Audience> audiences
) {}
