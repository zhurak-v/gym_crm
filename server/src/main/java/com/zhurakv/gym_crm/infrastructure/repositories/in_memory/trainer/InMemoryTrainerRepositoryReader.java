package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
public final class InMemoryTrainerRepositoryReader
        extends InMemoryRepositoryReader<Long, Trainer>
        implements TrainerRepositoryReader {

    public InMemoryTrainerRepositoryReader() {
        super(Long.class, Trainer.class);
    }

    @Override
    public List<Trainer> findBySpecializationsAndAudiences(
            final Set<Specialization> specializations,
            final Set<Audience> audiences
    ) {
        return this.storage().values().stream()
                .filter(t -> t.specializations().containsAll(specializations))
                .filter(t -> t.audiences().containsAll(audiences))
                .toList();
    }

    @Override
    public List<Trainer> findFreeTrainers(
            final Specialization type,
            final Audience audience,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        final List<Trainer> matchingTrainers = this.storage().values()
                .stream()
                .filter(t -> t.specializations().contains(type))
                .filter(t -> t.audiences().contains(audience))
                .toList();

        final List<Trainer> busyTrainers = this.storage(Training.class).values()
                .stream()
                .filter(t -> t.startedAt().isBefore(finishedAt)
                        && t.finishedAt().isAfter(startedAt))
                .map(Training::trainer)
                .toList();

        return matchingTrainers.stream()
                .filter(t -> !busyTrainers.contains(t))
                .toList();
    }

}