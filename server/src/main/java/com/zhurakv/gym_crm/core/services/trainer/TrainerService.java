package com.zhurakv.gym_crm.core.services.trainer;

import com.zhurakv.gym_crm.core.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.core.models.dtos.trainer.*;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface TrainerService {

    @NotNull
    List<TrainerResult> findBySpecializationsAndAudiences(final @NotNull FindTrainersDto dto);

    @NotNull
    List<TrainerResult> findFreeTrainers(@NotNull final FindFreeTrainersDto dto);

    @NotNull
    TrainerResult create(@NotNull final CreateTrainerDto dto);

    @NotNull
    TrainerResult update(@NotNull final UpdateTrainerDto dto);

    TrainerResult delete(@NotNull final DeleteDto dto);

}
