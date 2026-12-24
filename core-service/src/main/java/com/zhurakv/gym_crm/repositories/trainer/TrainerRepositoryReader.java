package com.zhurakv.gym_crm.repositories.trainer;

import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TrainerRepositoryReader extends RepositoryReader<Long, Trainer> {

    @NotNull
    Optional<Trainer> findByUserId(@NotNull final Long userId);

    @NotNull
    List<Trainer> findBySpecializations(@NotNull final Set<Specialization> specializations);

    @NotNull
    List<Trainer> findFreeTrainers(
            @NotNull final Specialization type,
            @NotNull final Instant startedAt,
            @NotNull final Instant finishedAt
    );

}