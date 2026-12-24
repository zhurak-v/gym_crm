package com.zhurakv.gym_crm.repositories.trainer.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.training.impl.in_memory.InMemoryTrainingRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainer;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTrainerRepositoryReaderTest extends InMemoryRepositoryReaderContract<Trainer> {

    private static final Instant SLOT_START = Instant.parse("2025-01-01T10:00:00Z");
    private static final Instant SLOT_END = Instant.parse("2025-01-01T11:00:00Z");

    private final InMemoryTrainerRepositoryReader reader = new InMemoryTrainerRepositoryReader();
    private final InMemoryTrainerRepositoryWriter writer = new InMemoryTrainerRepositoryWriter();
    private final InMemoryTrainingRepositoryWriter trainingWriter = new InMemoryTrainingRepositoryWriter();

    private final Trainer yoga = trainer(1L, Set.of(Specialization.YOGA));
    private final Trainer yogaAndPilates = trainer(2L, Set.of(Specialization.YOGA, Specialization.PILATES));
    private final Trainer boxing = trainer(3L, Set.of(Specialization.BOXING));

    @Override
    protected RepositoryReader<Long, Trainer> reader() {
        return this.reader;
    }

    @Override
    protected Class<Trainer> expectedEntityType() {
        return Trainer.class;
    }

    @Override
    protected Trainer newEntity(final long id) {
        return trainer(id);
    }

    @Override
    protected void persist(final Trainer entity) {
        this.writer.save(entity);
    }

    @Test
    void findBySpecializationsReturnsTrainersCoveringAllRequestedValues() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> yogaTrainers = this.reader.findBySpecializations(Set.of(Specialization.YOGA));
        final List<Trainer> yogaAndPilatesTrainers = this.reader.findBySpecializations(
                Set.of(Specialization.YOGA, Specialization.PILATES)
        );

        // Assert
        assertEquals(List.of(this.yoga, this.yogaAndPilates), yogaTrainers);
        assertEquals(List.of(this.yogaAndPilates), yogaAndPilatesTrainers);
    }

    @Test
    void findBySpecializationsTreatsEmptyCriterionAsMatchingAnyValue() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> anySpecialization = this.reader.findBySpecializations(Set.of());

        // Assert
        assertEquals(List.of(this.yoga, this.yogaAndPilates, this.boxing), anySpecialization);
    }

    @Test
    void findBySpecializationsReturnsEmptyListWhenNoTrainerMatches() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> bodybuilding = this.reader.findBySpecializations(Set.of(Specialization.BODYBUILDING));

        // Assert
        assertTrue(bodybuilding.isEmpty());
    }

    @Test
    void findFreeTrainersReturnsTrainersOfTypeWhenNoTrainingsExist() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> freeYogaTrainers = this.reader.findFreeTrainers(Specialization.YOGA, SLOT_START, SLOT_END);

        // Assert
        assertEquals(List.of(this.yoga, this.yogaAndPilates), freeYogaTrainers);
    }

    @Test
    void findFreeTrainersReturnsEmptyListWhenNoTrainerMatchesType() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> freeBodybuildingTrainers =
                this.reader.findFreeTrainers(Specialization.BODYBUILDING, SLOT_START, SLOT_END);

        // Assert
        assertTrue(freeBodybuildingTrainers.isEmpty());
    }

    @Test
    void findFreeTrainersExcludesTrainersWithOverlappingTraining() {
        // Arrange
        this.saveTrainers();
        this.trainingWriter.save(training(
                1L, this.yoga, SLOT_START.minusSeconds(1800), SLOT_START.plusSeconds(1800)));
        this.trainingWriter.save(training(
                2L, this.yogaAndPilates, SLOT_START.plusSeconds(600), SLOT_END.minusSeconds(600)));

        // Act
        final List<Trainer> freeYogaTrainers = this.reader.findFreeTrainers(Specialization.YOGA, SLOT_START, SLOT_END);

        // Assert
        assertTrue(freeYogaTrainers.isEmpty());
    }

    @Test
    void findFreeTrainersIncludesTrainersWhoseTrainingsOnlyTouchOrMissInterval() {
        // Arrange
        this.saveTrainers();
        this.trainingWriter.save(training(
                1L, this.yoga, SLOT_START.minusSeconds(3600), SLOT_START));
        this.trainingWriter.save(training(
                2L, this.yogaAndPilates, SLOT_END, SLOT_END.plusSeconds(3600)));
        this.trainingWriter.save(training(
                3L, this.yogaAndPilates, SLOT_START.minusSeconds(7200), SLOT_START.minusSeconds(3600)));

        // Act
        final List<Trainer> freeYogaTrainers = this.reader.findFreeTrainers(Specialization.YOGA, SLOT_START, SLOT_END);

        // Assert
        assertEquals(List.of(this.yoga, this.yogaAndPilates), freeYogaTrainers);
    }

    @Test
    void findFreeTrainersIgnoresOverlappingTrainingsOfOtherTrainers() {
        // Arrange
        this.saveTrainers();
        this.trainingWriter.save(training(1L, this.boxing, SLOT_START, SLOT_END));

        // Act
        final List<Trainer> freeYogaTrainers = this.reader.findFreeTrainers(Specialization.YOGA, SLOT_START, SLOT_END);

        // Assert
        assertEquals(List.of(this.yoga, this.yogaAndPilates), freeYogaTrainers);
    }

    private void saveTrainers() {
        List.of(this.yoga, this.yogaAndPilates, this.boxing).forEach(this.writer::save);
    }

}
