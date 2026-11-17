package com.zhurakv.gym_crm.infrastructure.repositories.seeders.employee;

import com.zhurakv.gym_crm.core.models.period.Period;
import com.zhurakv.gym_crm.core.models.salary.Salary;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Set;

public record EmployeeSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull Long userId,
        @NotNull Set<Period> workPeriods,
        @NotNull Salary salary
) {}
