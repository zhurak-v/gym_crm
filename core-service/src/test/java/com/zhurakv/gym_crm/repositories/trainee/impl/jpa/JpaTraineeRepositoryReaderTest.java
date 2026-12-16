package com.zhurakv.gym_crm.repositories.trainee.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReaderContract;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

class JpaTraineeRepositoryReaderTest extends JpaRepositoryReaderContract<Trainee> {

    @Override
    protected JpaRepositoryReader<Long, Trainee> createReader(final EntityManager entityManager) {
        return new JpaTraineeRepositoryReader(entityManager);
    }

    @Override
    protected Class<Trainee> expectedEntityType() {
        return Trainee.class;
    }

    @Override
    protected Trainee newEntity(final long id) {
        return trainee(id);
    }

    @Test
    void findByUserIdReturnsTraineeWhenFound() {
        // Arrange
        final Trainee entity = trainee(1L);
        final QueryStub<Trainee, Trainee> stub = this.stubEntityQuery(List.of(entity));
        final JpaTraineeRepositoryReader traineeReader = (JpaTraineeRepositoryReader) this.reader();

        // Act
        final Optional<Trainee> found = traineeReader.findByUserId(1L);

        // Assert
        assertEquals(entity, found.orElseThrow());
        verify(this.criteriaBuilder()).equal(stub.root().get("user").get("id"), 1L);
    }

    @Test
    void findByUserIdReturnsEmptyWhenNoTraineeMatches() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaTraineeRepositoryReader traineeReader = (JpaTraineeRepositoryReader) this.reader();

        // Act
        final Optional<Trainee> found = traineeReader.findByUserId(99L);

        // Assert
        assertTrue(found.isEmpty());
    }

}
