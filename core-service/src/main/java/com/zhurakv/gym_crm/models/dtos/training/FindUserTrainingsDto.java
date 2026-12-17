package com.zhurakv.gym_crm.models.dtos.training;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;

public record FindUserTrainingsDto(
        @JsonProperty("username")
        @NotNull @NotBlank String username,
        @JsonProperty("fromDate")
        LocalDate fromDate,
        @JsonProperty("toDate")
        LocalDate toDate,
        @JsonProperty("counterpartName")
        String counterpartName,
        @JsonProperty("type")
        Specialization type
) {}
