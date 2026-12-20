package com.zhurakv.gym_crm.controllers.common.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Schema(description = "Short trainer description")
public record TrainerSummaryResponse(
        @JsonProperty("id") Long id,
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("specialization") TrainingTypeResponse specialization,
        @JsonProperty("specializations") List<TrainingTypeResponse> specializations,
        @JsonProperty("audiences") Set<Audience> audiences
) {

    public static TrainerSummaryResponse of(final TrainerResult trainer) {
        final Specialization primary = specializationOf(trainer);
        return new TrainerSummaryResponse(
                trainer.entityResult().id(),
                trainer.userResult().username(),
                trainer.userResult().firstName(),
                trainer.userResult().lastName(),
                primary == null ? null : TrainingTypeResponse.of(primary),
                specializationsOf(trainer),
                trainer.audiences()
        );
    }

    public static Specialization specializationOf(final TrainerResult trainer) {
        return trainer.specializations().stream().min(Comparator.naturalOrder()).orElse(null);
    }

    public static List<TrainingTypeResponse> specializationsOf(final TrainerResult trainer) {
        return trainer.specializations().stream()
                .sorted(Comparator.naturalOrder())
                .map(TrainingTypeResponse::of)
                .toList();
    }

}
