package com.zhurakv.gym_crm.core.repositories.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public interface TrainerRepositoryReader extends EmployeeRepositoryReader<Trainer> {

    @NotNull
    List<Trainer> findBySpecializationsAndAudiences(
            @NotNull final Set<Specialization> specializations,
            @NotNull final Set<Trainer.Audience> audiences
    );

    @NotNull
    List<Trainer> findFreeTrainers(
            @NotNull final Specialization type,
            @NotNull final Trainer.Audience audience,
            @NotNull final Instant startedAt,
            @NotNull final Instant finishedAt
    );

}
