package com.zhurakv.gym_crm.repositories.impl.seeders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SeedProperties(
        Boolean enabled,
        @NotNull List<@Valid Step> steps
) {

    public SeedProperties {
        enabled = enabled == null || enabled;
        steps = steps == null ? List.of() : List.copyOf(steps);
    }

    public record Step(
            @NotBlank String name,
            @NotBlank String path
    ) {}
}