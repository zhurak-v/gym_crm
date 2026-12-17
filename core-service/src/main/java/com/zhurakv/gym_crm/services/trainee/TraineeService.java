package com.zhurakv.gym_crm.services.trainee;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.AttachTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainee.UpdateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.user.ChangeActivityDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface TraineeService {

    @NotNull
    TraineeResult create(@NotNull final CreateTraineeDto dto);

    @NotNull
    TraineeResult delete(@NotNull final DeleteDto dto);

    @NotNull
    TraineeResult findByUsername(@NotNull final FindUsersDto dto);

    @NotNull
    List<TraineeResult> findByTrainerUsername(@NotNull final FindUsersDto dto);

    @NotNull
    TraineeResult attachToUser(@NotNull final AttachTraineeDto dto);

    @NotNull
    TraineeResult update(@NotNull final UpdateTraineeDto dto);

    @NotNull
    TraineeResult changeStatus(@NotNull final ChangeActivityDto dto);

    @NotNull
    TraineeResult deleteByUsername(@NotNull final FindUsersDto dto);

}
