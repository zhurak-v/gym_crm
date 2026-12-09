package com.zhurakv.gym_crm.core.models.dtos;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record EntityResult(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull RecordState state
) {

    public static EntityResult of(@NotNull final Entity<Long> entity) {
        return new EntityResult(
                entity.id(),
                entity.createdAt(),
                entity.updatedAt().orElse(null),
                entity.state()
        );
    }

}
