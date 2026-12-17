package com.zhurakv.gym_crm.controllers.trainer.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainer.UpdateTrainerProfileDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateTrainerRequest(
        @JsonProperty("username")
        @NotBlank String username,
        @JsonProperty("firstName")
        @NotBlank String firstName,
        @JsonProperty("lastName")
        @NotBlank String lastName,
        @JsonProperty("isActive")
        @NotNull Boolean isActive
) {

    public UpdateTrainerProfileDto toDto() {
        return new UpdateTrainerProfileDto(this.username, this.firstName, this.lastName, this.isActive);
    }

}
