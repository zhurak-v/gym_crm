package com.zhurakv.gym_crm.repositories.training.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryWriterContract;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.training;

class InMemoryTrainingRepositoryWriterTest extends InMemoryRepositoryWriterContract<Training> {

    private final InMemoryTrainingRepositoryWriter writer = new InMemoryTrainingRepositoryWriter();
    private final InMemoryTrainingRepositoryReader reader = new InMemoryTrainingRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Training> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Training> reader() {
        return this.reader;
    }

    @Override
    protected Class<Training> expectedEntityType() {
        return Training.class;
    }

    @Override
    protected Training newEntity(final long id) {
        return training(id, trainee(id));
    }

}
