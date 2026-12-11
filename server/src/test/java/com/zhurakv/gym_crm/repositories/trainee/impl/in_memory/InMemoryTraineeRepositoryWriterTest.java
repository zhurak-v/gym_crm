package com.zhurakv.gym_crm.repositories.trainee.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.repositories.user.impl.in_memory.InMemoryUserRepositoryReader;

import java.util.List;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;

class InMemoryTraineeRepositoryWriterTest extends InMemoryRepositoryWriterContract<Trainee> {

    private final InMemoryTraineeRepositoryWriter writer = new InMemoryTraineeRepositoryWriter();
    private final InMemoryTraineeRepositoryReader reader = new InMemoryTraineeRepositoryReader();
    private final InMemoryUserRepositoryReader userReader = new InMemoryUserRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Trainee> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Trainee> reader() {
        return this.reader;
    }

    @Override
    protected Class<Trainee> expectedEntityType() {
        return Trainee.class;
    }

    @Override
    protected Trainee newEntity(final long id) {
        return trainee(id);
    }

    @Override
    protected List<Nested<Trainee, ?>> nested() {
        return List.of(
                new Nested<Trainee, User>(Trainee::user, this.userReader)
        );
    }

}
