package com.zhurakv.gym_crm.core.models.dtos.trainee;

import com.zhurakv.gym_crm.core.models.dtos.user.CreateUserDto;
import jakarta.validation.constraints.NotNull;

public record CreateTraineeDto(
        @NotNull CreateUserDto createUserDto
) {}
