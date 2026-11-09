package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainee;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryWriter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.trainee;
import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTraineeRepositoryReaderTest extends InMemoryRepositoryReaderContract<Trainee> {

    private final TraineeRepositoryReader reader = new InMemoryTraineeRepositoryReader();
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

    @Test
    void implementsTraineeRepositoryReaderPort() {
        // Act
        final Object reader = new InMemoryTraineeRepositoryReader();

        // Assert
        assertInstanceOf(TraineeRepositoryReader.class, reader);
    }

    @Test
    void ignoresUsersThatAreNotTrainees() {
        // Arrange
        new InMemoryUserRepositoryWriter<>(User.class).save(user(1L));

        // Act
        final boolean exists = this.reader.exists(1L);
        final Optional<Trainee> found = this.reader.find(1L);
        final long count = this.reader.count();
        final List<Trainee> entities = this.reader.findAll(all());

        // Assert
        assertFalse(exists);
        assertTrue(found.isEmpty());
        assertEquals(0L, count);
        assertTrue(entities.isEmpty());
    }

}
