package com.zhurakv.gym_crm.repositories.trainee;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface TraineeRepositoryReader extends RepositoryReader<Long, Trainee> {

    @NotNull
    Optional<Trainee> findByUserId(@NotNull final Long userId);

}