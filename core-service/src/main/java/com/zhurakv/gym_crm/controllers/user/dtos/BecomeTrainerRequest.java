package com.zhurakv.gym_crm.controllers.user.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record BecomeTrainerRequest(
        @JsonProperty("specialization")
        @NotNull Specialization specialization,
        @JsonProperty("audiences")
        Set<Audience> audiences
) {}
