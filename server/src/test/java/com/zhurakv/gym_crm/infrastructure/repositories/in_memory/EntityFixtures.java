package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.money.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.Set;

/**
 * Factory of domain entities used by repository tests.
 */
public final class EntityFixtures {

    private static final Currency UAH = Currency.getInstance("UAH");

    private EntityFixtures() {
    }

    public static User user(final long id) {
        return new User(
                id,
                "First" + id,
                "Last" + id,
                "First" + id + ".Last" + id,
                "password" + id,
                User.UserStatus.ACTIVE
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
                audiences,
                Money.of(BigDecimal.valueOf(20), UAH)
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

}
