package com.zhurakv.gym_crm.core.models.entities.trainer;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.money.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class Trainer extends AbstractEntity<Long> {

    private final Employee employee;
    private Set<Specialization> specializations;
    private Set<Audience> audiences;
    private Money hourlyRate;

    public Trainer(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Employee employee,
            final Set<Specialization> specializations,
            final Set<Audience> audiences,
            final Money hourlyRate
    ) {
        super(id, createdAt, updatedAt);
        this.employee = employee;
        this.specializations = specializations;
        this.audiences = audiences;
        this.hourlyRate = hourlyRate;
    }

    public Trainer(
            final Long id,
            final Employee employee,
            final Set<Specialization> specializations,
            final Set<Audience> audiences,
            final Money hourlyRate
    ) {
        super(id);
        this.employee = employee;
        this.specializations = specializations;
        this.audiences = audiences;
        this.hourlyRate = hourlyRate;
    }

    public Employee employee() {
        return this.employee;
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

    public Money hourlyRate() {
        return this.hourlyRate;
    }

    public Money setHourlyRate(final Money hourlyRate) {
        this.hourlyRate = hourlyRate;
        return this.hourlyRate;
    }

}