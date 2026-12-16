package com.zhurakv.gym_crm.repositories.training.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainer;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTrainingRepositoryReaderTest extends InMemoryRepositoryReaderContract<Training> {

    private static final Instant START = Instant.parse("2025-01-01T10:00:00Z");
    private static final Instant END = Instant.parse("2025-01-01T11:00:00Z");

    private final InMemoryTrainingRepositoryReader reader = new InMemoryTrainingRepositoryReader();
    private final InMemoryTrainingRepositoryWriter writer = new InMemoryTrainingRepositoryWriter();

    private final Trainer firstTrainer = trainer(1L);
    private final Trainer secondTrainer = trainer(2L);
    private final Trainee firstTrainee = trainee(10L);
    private final Trainee secondTrainee = trainee(20L);

    private final Training firstTrainerFirstTrainee = training(1L, this.firstTrainer, this.firstTrainee, START, END);
    private final Training firstTrainerSecondTrainee = training(2L, this.firstTrainer, this.secondTrainee, START, END);
    private final Training secondTrainerFirstTrainee = training(3L, this.secondTrainer, this.firstTrainee, START, END);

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

    @Override
    protected void persist(final Training entity) {
        this.writer.save(entity);
    }

    @Test
    void findByTraineeReturnsOnlyTrainingsOfGivenTrainee() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> trainings = this.reader.findByTrainee(10L);

        // Assert
        assertEquals(List.of(this.firstTrainerFirstTrainee, this.secondTrainerFirstTrainee), trainings);
    }

    @Test
    void findByTraineeReturnsEmptyListWhenTraineeHasNoTrainings() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> trainings = this.reader.findByTrainee(999L);

        // Assert
        assertTrue(trainings.isEmpty());
    }

    @Test
    void findByTrainerReturnsOnlyTrainingsOfGivenTrainer() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> trainings = this.reader.findByTrainer(1L);

        // Assert
        assertEquals(List.of(this.firstTrainerFirstTrainee, this.firstTrainerSecondTrainee), trainings);
    }

    @Test
    void findByTrainerReturnsEmptyListWhenTrainerHasNoTrainings() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> trainings = this.reader.findByTrainer(999L);

        // Assert
        assertTrue(trainings.isEmpty());
    }

    @Test
    void findByTrainerAndTraineeReturnsOnlyTrainingsMatchingBoth() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> trainings = this.reader.findByCriteria(
                1L,
                10L,
                null,
                null,
                null
        );

        // Assert
        assertEquals(List.of(this.firstTrainerFirstTrainee), trainings);
    }

    @Test
    void findByTrainerAndTraineeReturnsEmptyListWhenPairHasNoTrainings() {
        // Arrange
        this.saveTrainings();

        // Act
        final List<Training> trainings = this.reader.findByCriteria(
                2L,
                20L,
                null,
                null,
                null
        );

        // Assert
        assertTrue(trainings.isEmpty());
    }

    @Test
    void findersReturnEmptyListWhenNoTrainingsExist() {
        // Act
        final List<Training> byTrainee = this.reader.findByTrainee(10L);
        final List<Training> byTrainer = this.reader.findByTrainer(1L);
        final List<Training> byBoth = this.reader.findByCriteria(
                1L,
                10L,
                null,
                null,
                null
        );

        // Assert
        assertTrue(byTrainee.isEmpty());
        assertTrue(byTrainer.isEmpty());
        assertTrue(byBoth.isEmpty());
    }

    private void saveTrainings() {
        this.writer.save(this.firstTrainerFirstTrainee);
        this.writer.save(this.firstTrainerSecondTrainee);
        this.writer.save(this.secondTrainerFirstTrainee);
    }

}
