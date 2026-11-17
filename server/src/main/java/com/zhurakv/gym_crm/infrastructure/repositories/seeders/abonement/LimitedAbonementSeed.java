package com.zhurakv.gym_crm.infrastructure.repositories.seeders.abonement;

import jakarta.validation.constraints.NotNull;

public record LimitedAbonementSeed(
        @NotNull Long id,
        int remaining
) {}
