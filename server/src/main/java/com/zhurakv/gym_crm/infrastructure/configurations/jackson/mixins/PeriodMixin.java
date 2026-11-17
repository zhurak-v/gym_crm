package com.zhurakv.gym_crm.infrastructure.configurations.jackson.mixins;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.time.LocalDate;

public abstract class PeriodMixin {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public PeriodMixin(
            @JsonProperty("id") Long id,
            @JsonProperty("createdAt") Instant createdAt,
            @JsonProperty("updatedAt") Instant updatedAt,
            @JsonProperty("startDate") LocalDate startDate,
            @JsonProperty("endDate") LocalDate endDate
    ) {}

    @JsonProperty("startDate")
    public abstract LocalDate startDate();

    @JsonProperty("endDate")
    public abstract LocalDate endDate();

}