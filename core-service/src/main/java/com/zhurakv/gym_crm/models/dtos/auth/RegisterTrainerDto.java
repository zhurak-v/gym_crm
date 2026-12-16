package com.zhurakv.gym_crm.models.dtos.auth;

import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record RegisterTrainerDto(
        @NotNull String firstName,
        @NotNull String lastName,
        @NotNull Set<Specialization> specializations,
        @NotNull Set<Audience> audiences
) {}
