package com.zhurakv.gym_crm.services.trainee;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import jakarta.validation.constraints.NotNull;

public interface TraineeService {

    @NotNull
    TraineeResult create(@NotNull final CreateTraineeDto dto);

    @NotNull
    TraineeResult delete(@NotNull final DeleteDto dto);

}
