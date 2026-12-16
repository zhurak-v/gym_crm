package com.zhurakv.gym_crm.models.dtos.training;

import com.zhurakv.gym_crm.models.entities.trainer.Specialization;

import java.time.LocalDate;

public record FindTrainingDto(
        Long trainerId,
        Long traineeId,
        LocalDate fromDate,
        LocalDate toDate,
        Specialization specialization
) {
}
