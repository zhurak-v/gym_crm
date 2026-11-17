package com.zhurakv.gym_crm.core.models.entities.employee;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.period.Period;
import com.zhurakv.gym_crm.core.models.salary.Salary;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class Employee extends AbstractEntity<Long> {

    private final User user;
    private Set<Period> workPeriods;
    private Salary salary;

    public Employee(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final User user,
            final Set<Period> workPeriods,
            final Salary salary
    ) {
        super(id, createdAt, updatedAt);
        this.user = user;
        this.workPeriods = workPeriods;
        this.salary = salary;
    }

    public Employee(
            final Long id,
            final User user,
            final Set<Period> workPeriods,
            final Salary salary
    ) {
        super(id);
        this.user = user;
        this.workPeriods = workPeriods;
        this.salary = salary;
    }

    public User user() {
        return this.user;
    }

    public Set<Period> workPeriods() {
        return Collections.unmodifiableSet(this.workPeriods);
    }

    public Set<Period> setWorkPeriods(final Set<Period> workPeriods) {
        this.workPeriods = workPeriods;
        return Collections.unmodifiableSet(this.workPeriods);
    }

    public Salary salary() {
        return this.salary;
    }

    public Salary setSalary(final Salary salary) {
        this.salary = salary;
        return this.salary;
    }

}