package com.zhurakv.gym_crm.models.dtos.trainee;

import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import jakarta.validation.constraints.NotNull;

public record CreateTraineeDto(
        @NotNull CreateUserDto createUserDto
) {}
