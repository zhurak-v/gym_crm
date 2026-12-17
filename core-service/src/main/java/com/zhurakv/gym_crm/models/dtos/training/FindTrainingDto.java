package com.zhurakv.gym_crm.models.dtos.training;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;

import java.time.LocalDate;

public record FindTrainingDto(
        @JsonProperty("trainerId")
        Long trainerId,
        @JsonProperty("traineeId")
        Long traineeId,
        @JsonProperty("fromDate")
        LocalDate fromDate,
        @JsonProperty("toDate")
        LocalDate toDate,
        @JsonProperty("specialization")
        Specialization specialization
) {
}
