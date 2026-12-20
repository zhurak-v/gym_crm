package com.zhurakv.gym_crm.controllers.training.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.training.AddTrainingDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateTrainingRequest(
        @JsonProperty("traineeUsername")
        @NotBlank String traineeUsername,
        @JsonProperty("trainerUsername")
        @NotBlank String trainerUsername,
        @JsonProperty("name")
        @NotBlank String name,
        @JsonProperty("date")
        @NotNull LocalDate date,
        @JsonProperty("duration")
        @NotNull @Positive Long duration
) {

    public AddTrainingDto toDto() {
        return new AddTrainingDto(
                this.traineeUsername, this.trainerUsername, this.name, this.date, this.duration
        );
    }

}
