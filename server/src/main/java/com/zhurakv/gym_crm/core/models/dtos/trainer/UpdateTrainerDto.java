package com.zhurakv.gym_crm.core.models.dtos.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UpdateTrainerDto(
        @NotNull Long id,
        @NotNull Set<Specialization> specializations,
        @NotNull Set<Audience> audiences
) {}