package com.zhurakv.gym_crm.models.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.Entity;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record EntityResult(
        @JsonProperty("id")
        @NotNull Long id,
        @JsonProperty("createdAt")
        @NotNull Instant createdAt,
        @JsonProperty("updatedAt")
        Instant updatedAt,
        @JsonProperty("state")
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
