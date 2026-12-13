package com.zhurakv.gym_crm.repositories.impl.seeders;

import jakarta.validation.constraints.NotNull;

public interface Seeder {

    @NotNull
    String name();

    void seed(@NotNull final String path);
}