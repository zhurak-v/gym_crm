package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.money.Money;
import com.zhurakv.gym_crm.core.models.record.RecordState;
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
