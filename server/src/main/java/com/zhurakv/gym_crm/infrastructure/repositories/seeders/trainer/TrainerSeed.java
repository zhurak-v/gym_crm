package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.money.Money;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Set;

public record TrainerSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull Long employeeId,
        Set<Specialization> specializations,
        Set<Audience> audiences,
        Money hourlyRate
) {}
