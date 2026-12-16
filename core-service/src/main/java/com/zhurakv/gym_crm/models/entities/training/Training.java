package com.zhurakv.gym_crm.models.entities.training;

import com.zhurakv.gym_crm.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.Instant;

@Entity
@Table(
        name = "trainings",
        indexes = {
                @Index(name = "idx_trainings_trainer_id", columnList = "trainer_id"),
                @Index(name = "idx_trainings_trainee_id", columnList = "trainee_id"),
                @Index(name = "idx_trainings_name", columnList = "name"),
                @Index(name = "idx_trainings_type", columnList = "type")
        }
)
public class Training extends AbstractEntity<Long> {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "trainer_id", nullable = false)
    private Trainer trainer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "trainee_id", nullable = false)
    private Trainee trainee;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private Specialization type;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at", nullable = false)
    private Instant finishedAt;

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

    protected Training() {
        super();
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