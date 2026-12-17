package com.zhurakv.gym_crm.controllers.user.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.user.UpdateUserDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record UpdateUserRequest(
        @JsonProperty("firstName")
        @NotBlank String firstName,
        @JsonProperty("lastName")
        @NotBlank String lastName,
        @JsonProperty("dateOfBirth")
        @Past LocalDate dateOfBirth,
        @JsonProperty("address")
        String address
) {

    public UpdateUserDto toDto(final Long userId) {
        return new UpdateUserDto(userId, this.firstName, this.lastName, this.dateOfBirth, this.address);
    }

}
