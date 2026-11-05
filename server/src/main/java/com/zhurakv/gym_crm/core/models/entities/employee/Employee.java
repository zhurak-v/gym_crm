package com.zhurakv.gym_crm.core.models.entities.employee;

import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.period.Period;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class Employee extends User {

    private final Set<Period> workPeriods;
    private BigDecimal salary;

    public Employee(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Set<Role> roles,
            final Set<Period> workPeriods,
            final BigDecimal salary
    ) {
        super(id, createdAt, updatedAt, roles);
        this.workPeriods = workPeriods;
        this.salary = salary;
    }

    public Employee(
            final Long id,
            final Set<Role> roles,
            final Set<Period> workPeriods,
            final BigDecimal salary
    ) {
        super(id, roles);
        this.workPeriods = workPeriods;
        this.salary = salary;
    }

    public Set<Period> workPeriods() {
        return Collections.unmodifiableSet(this.workPeriods);
    }

    public BigDecimal salary() {
        return this.salary;
    }

    public BigDecimal setSalary(final BigDecimal salary) {
        this.salary = salary;
        return this.salary;
    }

}
