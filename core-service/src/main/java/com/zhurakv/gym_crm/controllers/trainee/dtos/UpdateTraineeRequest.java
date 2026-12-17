package com.zhurakv.gym_crm.controllers.trainee.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.trainee.UpdateTraineeDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateTraineeRequest(
        @JsonProperty("username")
        @NotBlank String username,
        @JsonProperty("firstName")
        @NotBlank String firstName,
        @JsonProperty("lastName")
        @NotBlank String lastName,
        @JsonProperty("dateOfBirth")
        LocalDate dateOfBirth,
        @JsonProperty("address")
        String address,
        @JsonProperty("isActive")
        @NotNull Boolean isActive
) {

    public UpdateTraineeDto toDto() {
        return new UpdateTraineeDto(
                this.username, this.firstName, this.lastName, this.dateOfBirth, this.address, this.isActive
        );
    }

}
