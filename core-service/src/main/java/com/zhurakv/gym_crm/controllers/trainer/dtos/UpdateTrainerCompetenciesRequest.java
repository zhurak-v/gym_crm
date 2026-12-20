package com.zhurakv.gym_crm.controllers.trainer.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainer.UpdateTrainerDto;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UpdateTrainerCompetenciesRequest(
        @JsonProperty("specializations")
        @NotEmpty Set<Specialization> specializations,
        @JsonProperty("audiences")
        @NotNull Set<Audience> audiences
) {

    public UpdateTrainerDto toDto(final Long id) {
        return new UpdateTrainerDto(id, this.specializations, this.audiences);
    }

}
