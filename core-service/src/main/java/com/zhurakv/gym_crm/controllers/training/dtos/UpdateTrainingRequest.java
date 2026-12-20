package com.zhurakv.gym_crm.controllers.training.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.training.UpdateTrainingDto;
import jakarta.validation.constraints.NotBlank;

public record UpdateTrainingRequest(
        @JsonProperty("name")
        @NotBlank String name
) {

    public UpdateTrainingDto toDto(final Long id) {
        return new UpdateTrainingDto(id, this.name);
    }

}
