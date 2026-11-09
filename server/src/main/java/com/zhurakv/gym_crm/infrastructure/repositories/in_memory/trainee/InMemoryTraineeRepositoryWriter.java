package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainee;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryTraineeRepositoryWriter
        extends InMemoryUserRepositoryWriter<Trainee>
        implements TraineeRepositoryWriter {

    public InMemoryTraineeRepositoryWriter() {
        super(Trainee.class);
    }

    @Override
    public Trainee save(final Trainee entity) {
        final Storage<Long, Trainee> traineeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireUnique(traineeeStorage, entity.id());

        this.put(userStorage, entity);
        return this.put(traineeeStorage, entity);
    }

    @Override
    public Trainee update(final Trainee entity) {
        final Storage<Long, Trainee> traineeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireExists(traineeeStorage, entity.id());

        this.put(userStorage, entity);
        return this.put(traineeeStorage, entity);
    }

    @Override
    public Trainee delete(final Long id) {
        final Storage<Long, Trainee> traineeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireExists(traineeeStorage, id);

        userStorage.remove(id);
        return traineeeStorage.remove(id);
    }

}
