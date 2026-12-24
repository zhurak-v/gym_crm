package com.zhurakv.gym_crm.controllers.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

public record BecomeTrainerRequest(
        @JsonProperty("specialization")
        @NotNull Specialization specialization
) {}
