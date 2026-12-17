package com.zhurakv.gym_crm.models.dtos.trainee;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import jakarta.validation.constraints.NotNull;

public record CreateTraineeDto(
        @JsonProperty("createUserDto")
        @NotNull CreateUserDto createUserDto
) {}
