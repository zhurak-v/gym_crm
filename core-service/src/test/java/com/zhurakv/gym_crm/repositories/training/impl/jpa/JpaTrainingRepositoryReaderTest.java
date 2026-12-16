package com.zhurakv.gym_crm.repositories.training.impl.jpa;

import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReaderContract;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

class JpaTrainingRepositoryReaderTest extends JpaRepositoryReaderContract<Training> {

    @Override
    protected JpaRepositoryReader<Long, Training> createReader(final EntityManager entityManager) {
        return new JpaTrainingRepositoryReader(entityManager);
    }

    @Override
    protected Class<Training> expectedEntityType() {
        return Training.class;
    }

    @Override
    protected Training newEntity(final long id) {
        return training(id, trainee(id));
    }

    @Test
    void findByTraineeReturnsTrainingsForGivenTrainee() {
        // Arrange
        final Training entity = this.newEntity(1L);
        final QueryStub<Training, Training> stub = this.stubEntityQuery(List.of(entity));
        final JpaTrainingRepositoryReader trainingReader = (JpaTrainingRepositoryReader) this.reader();

        // Act
        final List<Training> trainings = trainingReader.findByTrainee(5L);

        // Assert
        assertEquals(List.of(entity), trainings);
        verify(this.criteriaBuilder()).equal(stub.root().get("trainee").get("id"), 5L);
    }

    @Test
    void findByTraineeReturnsEmptyListWhenNoneMatch() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaTrainingRepositoryReader trainingReader = (JpaTrainingRepositoryReader) this.reader();

        // Act
        final List<Training> trainings = trainingReader.findByTrainee(5L);

        // Assert
        assertTrue(trainings.isEmpty());
    }

    @Test
    void findByTrainerReturnsTrainingsForGivenTrainer() {
        // Arrange
        final Training entity = this.newEntity(1L);
        final QueryStub<Training, Training> stub = this.stubEntityQuery(List.of(entity));
        final JpaTrainingRepositoryReader trainingReader = (JpaTrainingRepositoryReader) this.reader();

        // Act
        final List<Training> trainings = trainingReader.findByTrainer(7L);

        // Assert
        assertEquals(List.of(entity), trainings);
        verify(this.criteriaBuilder()).equal(stub.root().get("trainer").get("id"), 7L);
    }

    @Test
    void findByTrainerReturnsEmptyListWhenNoneMatch() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaTrainingRepositoryReader trainingReader = (JpaTrainingRepositoryReader) this.reader();

        // Act
        final List<Training> trainings = trainingReader.findByTrainer(7L);

        // Assert
        assertTrue(trainings.isEmpty());
    }

    @Test
    void findByTrainerAndTraineeReturnsMatchingTrainings() {
        // Arrange
        final Training entity = this.newEntity(1L);
        final QueryStub<Training, Training> stub = this.stubEntityQuery(List.of(entity));
        final JpaTrainingRepositoryReader trainingReader = (JpaTrainingRepositoryReader) this.reader();

        // Act
        final List<Training> trainings = trainingReader.findByCriteria(
                7L,
                5L,
                null,
                null,
                null
        );

        // Assert
        assertEquals(List.of(entity), trainings);
        verify(this.criteriaBuilder()).equal(stub.root().get("trainer").get("id"), 7L);
        verify(this.criteriaBuilder()).equal(stub.root().get("trainee").get("id"), 5L);
    }

    @Test
    void findByTrainerAndTraineeReturnsEmptyListWhenNoneMatch() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaTrainingRepositoryReader trainingReader = (JpaTrainingRepositoryReader) this.reader();

        // Act
        final List<Training> trainings = trainingReader.findByCriteria(
                7L,
                5L,
                null,
                null,
                null
        );

        // Assert
        assertTrue(trainings.isEmpty());
    }

}
