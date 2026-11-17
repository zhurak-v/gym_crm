package com.zhurakv.gym_crm.infrastructure.configurations.jackson.mixins;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.core.models.money.Money;
import com.zhurakv.gym_crm.core.models.salary.SalaryPeriod;

public abstract class SalaryMixin {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public SalaryMixin(
            @JsonProperty("amount") Money amount,
            @JsonProperty("period") SalaryPeriod period
    ) {}

    @JsonProperty("amount")
    public abstract Money amount();

    @JsonProperty("period")
    public abstract SalaryPeriod period();

}