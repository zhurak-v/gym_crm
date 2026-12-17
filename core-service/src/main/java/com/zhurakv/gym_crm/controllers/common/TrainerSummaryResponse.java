package com.zhurakv.gym_crm.controllers.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Comparator;

@Schema(description = "Short trainer description")
public record TrainerSummaryResponse(
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("specialization") TrainingTypeResponse specialization
) {

    public static TrainerSummaryResponse of(final TrainerResult trainer) {
        return new TrainerSummaryResponse(
                trainer.userResult().username(),
                trainer.userResult().firstName(),
                trainer.userResult().lastName(),
                trainer.specializations().stream()
                        .min(Comparator.naturalOrder())
                        .map(TrainingTypeResponse::of)
                        .orElse(null)
        );
    }

    public static Specialization specializationOf(final TrainerResult trainer) {
        return trainer.specializations().stream().min(Comparator.naturalOrder()).orElse(null);
    }

}
