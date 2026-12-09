package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryTrainerRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Trainer>
        implements TrainerRepositoryWriter {

    public InMemoryTrainerRepositoryWriter() {
        super(Long.class, Trainer.class);
    }

    @Override
    public Trainer save(final Trainer entity) {
        final Storage<Long, Trainer> trainerStorage = this.storage();

        this.requireUnique(trainerStorage, entity.id());

        this.cascade(entity);
        return this.put(trainerStorage, entity);
    }

    @Override
    public Trainer update(final Trainer entity) {
        final Storage<Long, Trainer> trainerStorage = this.storage();

        this.requireExists(trainerStorage, entity.id());

        this.cascade(entity);
        return this.put(trainerStorage, entity);
    }

    @Override
    public Trainer delete(final Long id) {
        return this.archive(id);
    }

    private void cascade(final Trainer trainer) {
        final Storage<Long, User> userStorage = this.storage(User.class);
        final User user = trainer.user();

        userStorage.put(user.id(), user);
    }

}