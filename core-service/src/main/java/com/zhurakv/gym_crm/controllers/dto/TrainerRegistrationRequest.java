package com.zhurakv.gym_crm.controllers.dto;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterDto;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterTrainerDto;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TrainerRegistrationRequest(
        @JsonProperty("firstName")
        @NotBlank String firstName,
        @JsonProperty("lastName")
        @NotBlank String lastName,
        @JsonProperty("specialization")
        @NotNull Specialization specialization
) {

    public RegisterTrainerDto toDto() {
        return new RegisterTrainerDto(
                new RegisterDto(this.firstName, this.lastName, null, null),
                Set.of(this.specialization)
        );
    }

}
