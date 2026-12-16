package com.zhurakv.gym_crm.repositories.trainer.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReaderContract;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaTrainerRepositoryReaderTest extends JpaRepositoryReaderContract<Trainer> {

    private static final Instant SLOT_START = Instant.parse("2025-01-01T10:00:00Z");
    private static final Instant SLOT_END = Instant.parse("2025-01-01T11:00:00Z");

    @Override
    protected JpaRepositoryReader<Long, Trainer> createReader(final EntityManager entityManager) {
        return new JpaTrainerRepositoryReader(entityManager);
    }

    @Override
    protected Class<Trainer> expectedEntityType() {
        return Trainer.class;
    }

    @Override
    protected Trainer newEntity(final long id) {
        return trainer(id);
    }

    @Test
    void findByUserIdReturnsTrainerWhenFound() {
        // Arrange
        final Trainer entity = trainer(1L);
        final QueryStub<Trainer, Trainer> stub = this.stubEntityQuery(List.of(entity));
        final JpaTrainerRepositoryReader trainerReader = (JpaTrainerRepositoryReader) this.reader();

        // Act
        final Optional<Trainer> found = trainerReader.findByUserId(1L);

        // Assert
        assertEquals(entity, found.orElseThrow());
        verify(this.criteriaBuilder()).equal(stub.root().get("user").get("id"), 1L);
    }

    @Test
    void findByUserIdReturnsEmptyWhenNoTrainerMatches() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaTrainerRepositoryReader trainerReader = (JpaTrainerRepositoryReader) this.reader();

        // Act
        final Optional<Trainer> found = trainerReader.findByUserId(99L);

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void findBySpecializationsAndAudiencesJoinsBothCollectionsWhenProvided() {
        // Arrange
        final Trainer entity = trainer(1L);
        final QueryStub<Trainer, Trainer> stub = this.stubEntityQuery(List.of(entity));
        final JpaTrainerRepositoryReader trainerReader = (JpaTrainerRepositoryReader) this.reader();

        // Act
        final List<Trainer> trainers = trainerReader.findBySpecializationsAndAudiences(
                Set.of(Specialization.YOGA), Set.of(Audience.WOMEN));

        // Assert
        assertEquals(List.of(entity), trainers);
        verify(stub.root()).join("specializations");
        verify(stub.root()).join("audiences");
        verify(stub.query()).distinct(true);
    }

    @Test
    void findBySpecializationsAndAudiencesSkipsJoinsWhenCriteriaAreEmpty() {
        // Arrange
        final Trainer entity = trainer(1L);
        final QueryStub<Trainer, Trainer> stub = this.stubEntityQuery(List.of(entity));
        final JpaTrainerRepositoryReader trainerReader = (JpaTrainerRepositoryReader) this.reader();

        // Act
        final List<Trainer> trainers = trainerReader.findBySpecializationsAndAudiences(Set.of(), Set.of());

        // Assert
        assertEquals(List.of(entity), trainers);
        verify(stub.root(), never()).join("specializations");
        verify(stub.root(), never()).join("audiences");
        verify(stub.query()).distinct(true);
    }

    @Test
    void findBySpecializationsAndAudiencesJoinsOnlySpecializationsWhenAudiencesEmpty() {
        // Arrange
        final QueryStub<Trainer, Trainer> stub = this.stubEntityQuery(List.of());
        final JpaTrainerRepositoryReader trainerReader = (JpaTrainerRepositoryReader) this.reader();

        // Act
        final List<Trainer> trainers = trainerReader.findBySpecializationsAndAudiences(
                Set.of(Specialization.BOXING), Set.of());

        // Assert
        assertTrue(trainers.isEmpty());
        verify(stub.root()).join("specializations");
        verify(stub.root(), never()).join("audiences");
    }

    @Test
    @SuppressWarnings("unchecked")
    void findFreeTrainersBuildsOverlapSubqueryAndReturnsMatchingTrainers() {
        // Arrange
        final Trainer freeTrainer = trainer(1L);
        final QueryStub<Trainer, Trainer> stub = this.stubEntityQuery(List.of(freeTrainer));
        final Subquery<Long> subquery = mock(Subquery.class, Answers.RETURNS_SELF);
        final Root<Training> trainingRoot = this.mockRoot();
        when(stub.query().subquery(Long.class)).thenReturn(subquery);
        when(subquery.from(Training.class)).thenReturn(trainingRoot);
        final JpaTrainerRepositoryReader trainerReader = (JpaTrainerRepositoryReader) this.reader();

        // Act
        final List<Trainer> trainers = trainerReader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, SLOT_START, SLOT_END);

        // Assert
        assertEquals(List.of(freeTrainer), trainers);
        verify(this.criteriaBuilder()).notEqual(trainingRoot.get("state"), RecordState.ARCHIVED);
        verify(this.criteriaBuilder()).lessThan(any(), eq(SLOT_END));
        verify(this.criteriaBuilder()).greaterThan(any(), eq(SLOT_START));
        verify(this.criteriaBuilder()).isMember(eq(Specialization.YOGA), any());
        verify(this.criteriaBuilder()).isMember(eq(Audience.WOMEN), any());
        verify(this.criteriaBuilder()).exists(subquery);
    }

    @Test
    @SuppressWarnings("unchecked")
    void findFreeTrainersReturnsEmptyListWhenNoTrainerIsAvailable() {
        // Arrange
        final QueryStub<Trainer, Trainer> stub = this.stubEntityQuery(List.of());
        final Subquery<Long> subquery = mock(Subquery.class, Answers.RETURNS_SELF);
        final Root<Training> trainingRoot = this.mockRoot();
        when(stub.query().subquery(Long.class)).thenReturn(subquery);
        when(subquery.from(Training.class)).thenReturn(trainingRoot);
        final JpaTrainerRepositoryReader trainerReader = (JpaTrainerRepositoryReader) this.reader();

        // Act
        final List<Trainer> trainers = trainerReader.findFreeTrainers(
                Specialization.YOGA, Audience.WOMEN, SLOT_START, SLOT_END);

        // Assert
        assertTrue(trainers.isEmpty());
    }

}
