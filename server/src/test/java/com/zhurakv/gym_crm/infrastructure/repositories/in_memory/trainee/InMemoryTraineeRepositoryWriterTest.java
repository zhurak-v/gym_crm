package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainee;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryWriter;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.trainee;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTraineeRepositoryWriterTest extends InMemoryRepositoryWriterContract<Trainee> {

    private final TraineeRepositoryWriter writer = new InMemoryTraineeRepositoryWriter();
    private final InMemoryTraineeRepositoryReader reader = new InMemoryTraineeRepositoryReader();
    private final UserRepositoryReader<User> userReader = new InMemoryUserRepositoryReader<>(User.class);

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
    protected List<RepositoryReader<Long, ?>> parentReaders() {
        return List.of(this.userReader);
    }

    @Test
    void implementsTraineeRepositoryWriterPort() {
        // Act
        final Object writer = new InMemoryTraineeRepositoryWriter();

        // Assert
        assertInstanceOf(TraineeRepositoryWriter.class, writer);
    }

    @Test
    void saveMakesTraineeVisibleThroughUserReader() {
        // Arrange
        final Trainee trainee = trainee(1L);

        // Act
        this.writer.save(trainee);

        // Assert
        assertSame(trainee, this.userReader.find(1L).orElseThrow());
    }

    @Test
    void updateReplacesTraineeEntryInUserStorage() {
        // Arrange
        this.writer.save(trainee(1L));
        final Trainee updated = trainee(1L);

        // Act
        this.writer.update(updated);

        // Assert
        assertSame(updated, this.userReader.find(1L).orElseThrow());
    }

    @Test
    void deleteRemovesTraineeFromUserStorage() {
        // Arrange
        this.writer.save(trainee(1L));

        // Act
        this.writer.delete(1L);

        // Assert
        assertTrue(this.userReader.find(1L).isEmpty());
    }

}
