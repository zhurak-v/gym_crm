package com.zhurakv.gym_crm.core.models.entities.trainer;

import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.entities.employee.Employee;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Period;
import java.util.Collections;
import java.util.Set;

public class Trainer extends Employee {

    public enum Specialization {
        BODYBUILDING,
        BOXING,
        PILATES,
        YOGA,
    }

    public enum TargetAudience {
        MEN,
        WOMEN,
        CHILDREN,
    }

    private final Set<Specialization> specializations;
    private final Set<TargetAudience> audiences;

    public Trainer(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Set<Role> roles,
            final Set<Period> workPeriods,
            final BigDecimal salary,
            final Set<Specialization> specializations,
            final Set<TargetAudience> audiences
    ) {
        super(id, createdAt, updatedAt, roles, workPeriods, salary);
        this.specializations = specializations;
        this.audiences = audiences;
    }

    public Trainer(
            final Long id,
            final Set<Role> roles,
            final Set<Period> workPeriods,
            final BigDecimal salary,
            final Set<Specialization> specializations,
            final Set<TargetAudience> audiences
    ) {
        super(id, roles, workPeriods, salary);
        this.specializations = specializations;
        this.audiences = audiences;
    }

    public Set<Specialization> specializations() {
        return Collections.unmodifiableSet(this.specializations);
    }

    public Set<TargetAudience> audiences() {
        return Collections.unmodifiableSet(this.audiences);
    }

}
