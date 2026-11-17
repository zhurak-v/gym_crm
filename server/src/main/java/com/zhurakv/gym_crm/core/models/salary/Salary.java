package com.zhurakv.gym_crm.core.models.salary;

import com.zhurakv.gym_crm.core.models.money.Money;

public final class Salary {

    private Money amount;
    private SalaryPeriod period;

    public Salary(final Money amount, final SalaryPeriod period) {
        this.amount = amount;
        this.period = period;
    }

    public Money amount() {
        return this.amount;
    }

    public Money setAmount(final Money amount) {
        this.amount = amount;
        return this.amount;
    }

    public SalaryPeriod period() {
        return this.period;
    }

    public SalaryPeriod setPeriod(final SalaryPeriod period) {
        this.period = period;
        return this.period;
    }
}