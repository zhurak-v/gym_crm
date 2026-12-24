package com.zhurakv.gym_crm.controllers.dto;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainer.UpdateTrainerDto;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotEmpty;

public record UpdateTrainerCompetenciesRequest(
        @JsonProperty("specializations")
        @NotEmpty Set<Specialization> specializations
) {

    public UpdateTrainerDto toDto(final Long id) {
        return new UpdateTrainerDto(id, this.specializations);
    }

}
