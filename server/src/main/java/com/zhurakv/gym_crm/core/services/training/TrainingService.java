package com.zhurakv.gym_crm.core.services.training;

import com.zhurakv.gym_crm.core.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.core.models.dtos.training.CreateTrainingDto;
import com.zhurakv.gym_crm.core.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.core.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.core.models.dtos.training.UpdateTrainingDto;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface TrainingService {

    @NotNull
    List<TrainingResult> findByTrainerAndTrainee(@NotNull final FindTrainingDto dto);

    @NotNull
    TrainingResult create(@NotNull final CreateTrainingDto dto);

    @NotNull
    TrainingResult update(@NotNull final UpdateTrainingDto dto);

    @NotNull
    TrainingResult delete(@NotNull final DeleteDto dto);


}
