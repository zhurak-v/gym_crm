package com.zhurakv.gym_crm.controllers.common.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Training type reference")
public record TrainingTypeResponse(
        @JsonProperty("id")
        @Schema(example = "1") int id,
        @JsonProperty("name")
        @Schema(example = "BODYBUILDING") String name
) {

    public static TrainingTypeResponse of(final Specialization specialization) {
        return new TrainingTypeResponse(specialization.ordinal() + 1, specialization.name());
    }

}
