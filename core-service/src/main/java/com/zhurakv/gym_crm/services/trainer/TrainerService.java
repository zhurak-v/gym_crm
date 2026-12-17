package com.zhurakv.gym_crm.services.trainer;

import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainer.*;
import com.zhurakv.gym_crm.models.dtos.user.ChangeActivityDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Set;

public interface TrainerService {

    @NotNull
    TrainerResult attachToUser(@NotNull final AttachTrainerDto dto);

    @NotNull
    List<TrainerResult> findBySpecializationsAndAudiences(final @NotNull FindTrainersDto dto);

    @NotNull
    List<TrainerResult> findFreeTrainers(@NotNull final FindFreeTrainersDto dto);

    @NotNull
    TrainerResult create(@NotNull final CreateTrainerDto dto);

    @NotNull
    TrainerResult update(@NotNull final UpdateTrainerDto dto);

    TrainerResult delete(@NotNull final DeleteDto dto);

    @NotNull
    TrainerResult findByUsername(@NotNull final FindUsersDto dto);

    @NotNull
    List<TrainerResult> findByUsernames(@NotNull final Set<String> usernames);

    @NotNull
    List<TrainerResult> findByTraineeUsername(@NotNull final FindUsersDto dto);

    @NotNull
    TraineeTrainersResult findTraineeTrainers(@NotNull final FindUsersDto dto);

    @NotNull
    TrainerResult updateProfile(@NotNull final UpdateTrainerProfileDto dto);

    @NotNull
    TrainerResult changeStatus(@NotNull final ChangeActivityDto dto);

}
