package com.zhurakv.gym_crm.core.services.trainee;

import com.zhurakv.gym_crm.core.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.core.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.core.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.core.models.dtos.trainer.CreateTrainerDto;
import com.zhurakv.gym_crm.core.models.dtos.trainer.FindTrainersDto;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface TraineeService {

    @NotNull
    TraineeResult create(@NotNull final CreateTraineeDto dto);

    @NotNull
    TraineeResult delete(@NotNull final DeleteDto dto);

}
