package com.zhurakv.gym_crm.infrastructure.configurations.jackson.mixins;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Currency;

public abstract class MoneyMixin {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public MoneyMixin(
            @JsonProperty("amount") BigDecimal amount,
            @JsonProperty("currency") Currency currency
    ) {}

}