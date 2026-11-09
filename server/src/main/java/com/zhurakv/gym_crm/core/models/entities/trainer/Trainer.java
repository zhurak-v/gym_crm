package com.zhurakv.gym_crm.core.models.entities.trainer;

import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.period.Period;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class Trainer extends Employee {

    public enum Audience {
        MEN,
        WOMEN,
        CHILDREN,
    }

    private Set<Specialization> specializations;
    private Set<Audience> audiences;
    private BigDecimal hourlyRate;

    public Trainer(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final UserStatus status,
            final Set<Role> roles,
            final Set<Period> workPeriods,
            final BigDecimal salary,
            final BigDecimal hourlyRate,
            final Set<Specialization> specializations,
            final Set<Audience> audiences
    ) {
        super(id, createdAt, updatedAt, status, roles, workPeriods, salary);
        this.specializations = specializations;
        this.audiences = audiences;
        this.hourlyRate = hourlyRate;
    }

    public Trainer(
            final Long id,
            final UserStatus status,
            final Set<Role> roles,
            final Set<Period> workPeriods,
            final BigDecimal salary,
            final Set<Specialization> specializations,
            final Set<Audience> audiences,
            final BigDecimal hourlyRate
    ) {
        super(id, status, roles, workPeriods, salary);
        this.specializations = specializations;
        this.audiences = audiences;
        this.hourlyRate = hourlyRate;
    }

    public Set<Specialization> specializations() {
        return Collections.unmodifiableSet(this.specializations);
    }

    public Set<Specialization> setSpecializations(final Set<Specialization> specializations) {
        this.specializations = specializations;
        return Collections.unmodifiableSet(this.specializations);
    }

    public Set<Audience> audiences() {
        return Collections.unmodifiableSet(this.audiences);
    }

    public Set<Audience> setAudiences(final Set<Audience> audiences) {
        this.audiences = audiences;
        return Collections.unmodifiableSet(this.audiences);
    }

    public BigDecimal hourlyRate() {
        return this.hourlyRate;
    }

    public BigDecimal setHourlyRate(final BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
        return this.hourlyRate;
    }

}
