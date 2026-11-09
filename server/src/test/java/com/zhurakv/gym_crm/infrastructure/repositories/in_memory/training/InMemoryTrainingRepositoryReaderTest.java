package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.training;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.trainee;
import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTrainingRepositoryReaderTest extends InMemoryRepositoryReaderContract<Training> {

    private final InMemoryTrainingRepositoryReader reader = new InMemoryTrainingRepositoryReader();
    private final InMemoryTrainingRepositoryWriter writer = new InMemoryTrainingRepositoryWriter();

    private final Trainee firstTrainee = trainee(1L);
    private final Trainee secondTrainee = trainee(2L);

    private final Training firstTraineeMorning = training(1L, this.firstTrainee);
    private final Training secondTraineeMorning = training(2L, this.secondTrainee);
    private final Training firstTraineeEvening = training(3L, this.firstTrainee);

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

    @Override
    protected void persist(final Training entity) {
        this.writer.save(entity);
    }

    @Test
    void implementsTrainingRepositoryReaderPort() {
        // Act
        final Object reader = new InMemoryTrainingRepositoryReader();

        // Assert
        assertInstanceOf(TrainingRepositoryReader.class, reader);
    }

    @Test
    void findByTraineeReturnsOnlyTrainingsOfGivenTraineeInWriteOrder() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> firstTraineeTrainings = this.reader.findByTrainee(1L);

        // Assert
        assertEquals(List.of(this.firstTraineeMorning, this.firstTraineeEvening), firstTraineeTrainings);
    }

    @Test
    void findByTraineeReturnsEmptyListWhenTraineeHasNoTrainings() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> missingTraineeTrainings = this.reader.findByTrainee(99L);

        // Assert
        assertTrue(missingTraineeTrainings.isEmpty());
    }

    @Test
    void findByTraineeReturnsEmptyListWhenStorageIsEmpty() {
        // Act
        final List<Training> trainings = this.reader.findByTrainee(1L);

        // Assert
        assertTrue(trainings.isEmpty());
    }

    private void saveTrainings() {
        List.of(this.firstTraineeMorning, this.secondTraineeMorning, this.firstTraineeEvening)
                .forEach(this.writer::save);
    }

}
