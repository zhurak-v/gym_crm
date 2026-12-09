package com.zhurakv.gym_crm.core.models.entities.training;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.record.RecordState;

import java.time.Duration;
import java.time.Instant;

public class Training extends AbstractEntity<Long> {

    private final Trainer trainer;
    private final Trainee trainee;
    private String name;
    private final Specialization type;
    private final Instant startedAt;
    private final Instant finishedAt;

    public Training(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final RecordState state,
            final Trainer trainer,
            final Trainee trainee,
            final String name,
            final Specialization type,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        super(id, createdAt, updatedAt, state);
        this.trainer = trainer;
        this.trainee = trainee;
        this.name = name;
        this.type = type;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    public Training(
            final Long id,
            final Trainer trainer,
            final Trainee trainee,
            final String name,
            final Specialization type,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        super(id);
        this.trainer = trainer;
        this.trainee = trainee;
        this.name = name;
        this.type = type;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    public Trainer trainer() {
        return this.trainer;
    }

    public Trainee trainee() {
        return this.trainee;
    }

    public String name() {
        return this.name;
    }

    public String setName(final String name) {
        this.name = name;
        return this.name;
    }

    public Specialization type() {
        return this.type;
    }

    public Instant startedAt() {
        return this.startedAt;
    }

    public boolean started() {
        return this.startedAt.isBefore(Instant.now());
    }

    public Instant finishedAt() {
        return this.finishedAt;
    }

    public Duration duration() {
        return Duration.between(this.startedAt, this.finishedAt);
    }

    public boolean finished() {
        return this.finishedAt.isBefore(Instant.now());
    }

}