package com.zhurakv.gym_crm.infrastructure.repositories.seeders.membership_plan;

import jakarta.validation.constraints.NotNull;

public record LimitedMembershipPlanSeed(
        @NotNull Long id,
        int limit
) {
}
