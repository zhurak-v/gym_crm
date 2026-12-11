package com.zhurakv.gym_crm.services.training;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.training.CreateTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.models.dtos.training.UpdateTrainingDto;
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
