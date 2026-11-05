package com.zhurakv.gym_crm.core.models.auditable;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Optional;

public interface Auditable {

    @NotNull
    Instant createdAt();

    @NotNull
    Optional<Instant> updatedAt();

    @NotNull
    Instant setUpdatedAt(@NotNull final Instant updatedAt);

}
