package com.zhurakv.gym_crm.controllers.trainee.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateTraineeTrainersRequest(
        @JsonProperty("traineeUsername")
        @NotBlank String traineeUsername,
        @JsonProperty("trainers")
        @NotNull List<@Valid TrainerUsername> trainers
) {

    public record TrainerUsername(
            @JsonProperty("username")
            @NotBlank String username
    ) {}

}
