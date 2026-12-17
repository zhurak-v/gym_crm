package com.zhurakv.gym_crm.repositories.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.models.entities.user.User;

import java.time.LocalDate;
import java.time.Instant;
import java.util.Set;

/**
 * Factory of domain entities used by repository tests.
 */
public final class EntityFixtures {

    private EntityFixtures() {
    }

    public static User user(final long id) {
        return new User(
                id,
                "First" + id,
                "Last" + id,
                "First" + id + ".Last" + id,
                "password" + id,
                Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"
        );
    }

    public static Trainee trainee(final long id) {
        return new Trainee(id, user(id));
    }

    public static Trainer trainer(final long id) {
        return trainer(id, Set.of(Specialization.YOGA), Set.of(Audience.WOMEN));
    }

    public static Trainer trainer(
            final long id,
            final Set<Specialization> specializations,
            final Set<Audience> audiences
    ) {
        return new Trainer(
                id,
                user(id),
                specializations,
                audiences
        );
    }

    public static Training training(final long id, final Trainee trainee) {
        final Instant startedAt = Instant.parse("2025-01-01T10:00:00Z");
        return training(id, trainer(id), trainee, startedAt, startedAt.plusSeconds(3600));
    }

    public static Training training(
            final long id,
            final Trainer trainer,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        return training(id, trainer, trainee(id), startedAt, finishedAt);
    }

    public static Training training(
            final long id,
            final Trainer trainer,
            final Trainee trainee,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        return new Training(
                id,
                trainer,
                trainee,
                "training-" + id,
                Specialization.YOGA,
                startedAt,
                finishedAt
        );
    }

    public static Session session(final long id) {
        return session(id, user(id));
    }

    public static Session session(final long id, final User user) {
        return new Session(
                id,
                user,
                Instant.parse("2025-01-01T12:00:00Z")
        );
    }

}
