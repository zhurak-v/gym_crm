package com.zhurakv.gym_crm.repositories.trainee.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReaderContract;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;

class InMemoryTraineeRepositoryReaderTest extends InMemoryRepositoryReaderContract<Trainee> {

    private final InMemoryTraineeRepositoryReader reader = new InMemoryTraineeRepositoryReader();
    private final InMemoryTraineeRepositoryWriter writer = new InMemoryTraineeRepositoryWriter();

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
    protected void persist(final Trainee entity) {
        this.writer.save(entity);
    }

}
