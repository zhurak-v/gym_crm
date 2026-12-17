package com.zhurakv.gym_crm.models.dtos.trainer;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record CreateTrainerDto(
    @JsonProperty("createUserDto")
    @NotNull CreateUserDto createUserDto,
    @JsonProperty("specializations")
    @NotNull Set<Specialization> specializations,
    @JsonProperty("audiences")
    @NotNull Set<Audience> audiences
) {}
