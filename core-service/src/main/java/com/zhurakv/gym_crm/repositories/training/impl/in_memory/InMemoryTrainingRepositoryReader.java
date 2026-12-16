package com.zhurakv.gym_crm.repositories.training.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;

@Service
public final class InMemoryTrainingRepositoryReader
        extends InMemoryRepositoryReader<Long, Training>
        implements TrainingRepositoryReader {

    public InMemoryTrainingRepositoryReader() {
        super(Long.class, Training.class);
    }

    @Override
    public List<Training> findByTrainee(final Long id) {
        return this.storage().values().stream()
                .filter(t -> t.trainee().id().equals(id))
                .toList();
    }

    @Override
    public List<Training> findByTrainer(final Long id) {
        return this.storage().values().stream()
                .filter(t -> t.trainer().id().equals(id))
                .toList();
    }

    @Override
    public List<Training> findByCriteria(
            final Long trainerId,
            final Long traineeId,
            final LocalDate fromDate,
            final LocalDate toDate,
            final Specialization specialization
    ) {
        final Storage<Long, Training> storage = this.storage();

        Stream<Training> stream = storage.values().stream();

        if (trainerId == null && traineeId == null) {
            return List.of();
        }

        if (trainerId != null) {
            stream = stream.filter(t -> t.trainer().id().equals(trainerId));
        }

        if (traineeId != null) {
            stream = stream.filter(t -> t.trainee().id().equals(traineeId));
        }

        if (fromDate != null) {
            stream = stream.filter(t -> t.startedAt().isAfter(
                    this.toInstant(fromDate)
            ));
        }

        if (toDate != null) {
            stream = stream.filter(t -> t.finishedAt().isBefore(
                    this.toInstant(toDate)
            ));
        }

        if (specialization != null) {
            stream = stream.filter(t -> t.type().equals(specialization));
        }

        return stream.toList();
    }

    private Instant toInstant(final LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }

}
