package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainee;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryTraineeRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Trainee>
        implements TraineeRepositoryWriter {

    public InMemoryTraineeRepositoryWriter() {
        super(Long.class, Trainee.class);
    }

    @Override
    public Trainee save(final Trainee entity) {
        final Storage<Long, Trainee> traineeStorage = this.storage();

        this.requireUnique(traineeStorage, entity.id());

        this.cascade(entity);
        return this.put(traineeStorage, entity);
    }

    @Override
    public Trainee update(final Trainee entity) {
        final Storage<Long, Trainee> traineeStorage = this.storage();

        this.requireExists(traineeStorage, entity.id());

        this.cascade(entity);
        return this.put(traineeStorage, entity);
    }

    @Override
    public Trainee delete(final Long id) {
        return this.archive(id);
    }

    private void cascade(final Trainee trainee) {
        final Storage<Long, User> userStorage = this.storage(User.class);
        final User user = trainee.user();

        userStorage.put(user.id(), user);
    }

}