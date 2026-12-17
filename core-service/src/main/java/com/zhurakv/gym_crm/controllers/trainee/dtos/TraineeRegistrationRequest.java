package com.zhurakv.gym_crm.controllers.trainee.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterDto;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterTraineeDto;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record TraineeRegistrationRequest(
        @JsonProperty("firstName")
        @NotBlank String firstName,
        @JsonProperty("lastName")
        @NotBlank String lastName,
        @JsonProperty("dateOfBirth")
        LocalDate dateOfBirth,
        @JsonProperty("address")
        String address
) {

    public RegisterTraineeDto toDto() {
        return new RegisterTraineeDto(new RegisterDto(
                this.firstName, this.lastName, this.dateOfBirth, this.address
        ));
    }

}
