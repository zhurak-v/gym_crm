package com.zhurakv.gym_crm.models.expirable;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public interface Expirable {

    @NotNull
    Instant issuedAt();

    @NotNull
    Instant expiresAt();

    default boolean expired(@NotNull final Instant now) {
        return !now.isBefore(this.expiresAt());
    }

}
