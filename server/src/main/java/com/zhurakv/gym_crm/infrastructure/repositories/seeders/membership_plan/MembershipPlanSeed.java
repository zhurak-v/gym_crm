package com.zhurakv.gym_crm.infrastructure.repositories.seeders.membership_plan;

import com.zhurakv.gym_crm.core.models.money.Money;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Objects;

public record MembershipPlanSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        String name,
        String description,
        @NotNull Money price
) {
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof final MembershipPlanSeed that)) {
            return false;
        }

        return Objects.equals(this.id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.id);
    }
}
