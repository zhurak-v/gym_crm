package com.zhurakv.gym_crm.models.dtos.trainer;

import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record CreateTrainerDto(
    @NotNull CreateUserDto createUserDto,
    @NotNull Set<Specialization> specializations,
    @NotNull Set<Audience> audiences
) {}
