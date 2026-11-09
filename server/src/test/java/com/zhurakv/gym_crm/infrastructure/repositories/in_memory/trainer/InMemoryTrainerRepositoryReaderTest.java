package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer.Audience;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.training.InMemoryTrainingRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.trainer;
import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTrainerRepositoryReaderTest extends InMemoryRepositoryReaderContract<Trainer> {

    private static final Instant SLOT_START = Instant.parse("2025-01-01T10:00:00Z");
    private static final Instant SLOT_END = Instant.parse("2025-01-01T11:00:00Z");

    private final InMemoryTrainerRepositoryReader reader = new InMemoryTrainerRepositoryReader();
    private final InMemoryTrainerRepositoryWriter writer = new InMemoryTrainerRepositoryWriter();
    private final InMemoryTrainingRepositoryWriter trainingWriter = new InMemoryTrainingRepositoryWriter();

    private final Trainer yogaForWomen = trainer(
            1L, Set.of(Specialization.YOGA), Set.of(Audience.WOMEN));
    private final Trainer yogaAndPilatesForAll = trainer(
            2L,
            Set.of(Specialization.YOGA, Specialization.PILATES),
            Set.of(Audience.MEN, Audience.WOMEN, Audience.CHILDREN)
    );
    private final Trainer boxingForMen = trainer(
            3L, Set.of(Specialization.BOXING), Set.of(Audience.MEN));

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
    void findBySpecializationsAndAudiencesReturnsTrainersCoveringAllRequestedValues() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> yogaTrainersForWomen = this.reader.findBySpecializationsAndAudiences(
                Set.of(Specialization.YOGA),
                Set.of(Audience.WOMEN)
        );
        final List<Trainer> yogaAndPilatesTrainersForChildren = this.reader.findBySpecializationsAndAudiences(
                Set.of(Specialization.YOGA, Specialization.PILATES),
                Set.of(Audience.CHILDREN)
        );

        // Assert
        assertEquals(List.of(this.yogaForWomen, this.yogaAndPilatesForAll), yogaTrainersForWomen);
        assertEquals(List.of(this.yogaAndPilatesForAll), yogaAndPilatesTrainersForChildren);
    }

    @Test
    void findBySpecializationsAndAudiencesTreatsEmptyCriterionAsMatchingAnyValue() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> anySpecializationAnyAudience =
                this.reader.findBySpecializationsAndAudiences(Set.of(), Set.of());
        final List<Trainer> anySpecializationForMen =
                this.reader.findBySpecializationsAndAudiences(Set.of(), Set.of(Audience.MEN));

        // Assert
        assertEquals(
                List.of(this.yogaForWomen, this.yogaAndPilatesForAll, this.boxingForMen),
                anySpecializationAnyAudience
        );
        assertEquals(List.of(this.yogaAndPilatesForAll, this.boxingForMen), anySpecializationForMen);
    }

    @Test
    void findBySpecializationsAndAudiencesReturnsEmptyListWhenNoTrainerMatches() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> boxingForChildren = this.reader.findBySpecializationsAndAudiences(
                Set.of(Specialization.BOXING),
                Set.of(Audience.CHILDREN)
        );
        final List<Trainer> bodybuildingForAnyAudience = this.reader.findBySpecializationsAndAudiences(
                Set.of(Specialization.BODYBUILDING),
                Set.of()
        );

        // Assert
        assertTrue(boxingForChildren.isEmpty());
        assertTrue(bodybuildingForAnyAudience.isEmpty());
    }

    @Test
    void findFreeTrainersReturnsTrainersMatchingTypeAndAudienceWhenNoTrainingsExist() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> freeYogaTrainersForWomen = this.reader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, SLOT_START, SLOT_END);

        // Assert
        assertEquals(List.of(this.yogaForWomen, this.yogaAndPilatesForAll), freeYogaTrainersForWomen);
    }

    @Test
    void findFreeTrainersReturnsEmptyListWhenNoTrainerMatchesTypeAndAudience() {
        // Arrange
        this.saveTrainers();

        // Act
        final List<Trainer> freeBoxingTrainersForChildren = this.reader.findFreeTrainers(
                Specialization.BOXING, Audience.CHILDREN, SLOT_START, SLOT_END);

        // Assert
        assertTrue(freeBoxingTrainersForChildren.isEmpty());
    }

    @Test
    void findFreeTrainersExcludesTrainersWithOverlappingTraining() {
        // Arrange
        this.saveTrainers();
        this.trainingWriter.save(training(
                1L, this.yogaForWomen, SLOT_START.minusSeconds(1800), SLOT_START.plusSeconds(1800)));
        this.trainingWriter.save(training(
                2L, this.yogaAndPilatesForAll, SLOT_START.plusSeconds(600), SLOT_END.minusSeconds(600)));

        // Act
        final List<Trainer> freeYogaTrainersForWomen = this.reader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, SLOT_START, SLOT_END);

        // Assert
        assertTrue(freeYogaTrainersForWomen.isEmpty());
    }

    @Test
    void findFreeTrainersIncludesTrainersWhoseTrainingsOnlyTouchOrMissInterval() {
        // Arrange
        this.saveTrainers();
        this.trainingWriter.save(training(
                1L, this.yogaForWomen, SLOT_START.minusSeconds(3600), SLOT_START));
        this.trainingWriter.save(training(
                2L, this.yogaAndPilatesForAll, SLOT_END, SLOT_END.plusSeconds(3600)));
        this.trainingWriter.save(training(
                3L, this.yogaAndPilatesForAll, SLOT_START.minusSeconds(7200), SLOT_START.minusSeconds(3600)));

        // Act
        final List<Trainer> freeYogaTrainersForWomen = this.reader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, SLOT_START, SLOT_END);

        // Assert
        assertEquals(List.of(this.yogaForWomen, this.yogaAndPilatesForAll), freeYogaTrainersForWomen);
    }

    @Test
    void findFreeTrainersIgnoresOverlappingTrainingsOfOtherTrainers() {
        // Arrange
        this.saveTrainers();
        this.trainingWriter.save(training(1L, this.boxingForMen, SLOT_START, SLOT_END));

        // Act
        final List<Trainer> freeYogaTrainersForWomen = this.reader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, SLOT_START, SLOT_END);

        // Assert
        assertEquals(List.of(this.yogaForWomen, this.yogaAndPilatesForAll), freeYogaTrainersForWomen);
    }

    private void saveTrainers() {
        List.of(this.yogaForWomen, this.yogaAndPilatesForAll, this.boxingForMen).forEach(this.writer::save);
    }

}
