package com.zhurakv.gym_crm.repositories.impl.seeders.trainer;

import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Set;

public record TrainerSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull RecordState state,
        @NotNull Long userId,
        Set<Specialization> specializations,
        Set<Audience> audiences
) {}
