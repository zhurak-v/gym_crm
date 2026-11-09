package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.training;

import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.core.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;
import org.junit.jupiter.api.Test;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.training;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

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
        return training(id);
    }

    @Test
    void implementsTrainingRepositoryWriterPort() {
        // Act
        final Object writer = new InMemoryTrainingRepositoryWriter();

        // Assert
        assertInstanceOf(TrainingRepositoryWriter.class, writer);
    }

}
