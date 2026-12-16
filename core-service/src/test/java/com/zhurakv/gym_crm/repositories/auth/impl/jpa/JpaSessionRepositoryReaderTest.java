package com.zhurakv.gym_crm.repositories.auth.impl.jpa;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReaderContract;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.session;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

class JpaSessionRepositoryReaderTest extends JpaRepositoryReaderContract<Session> {

    @Override
    protected JpaRepositoryReader<Long, Session> createReader(final EntityManager entityManager) {
        return new JpaSessionRepositoryReader(entityManager);
    }

    @Override
    protected Class<Session> expectedEntityType() {
        return Session.class;
    }

    @Override
    protected Session newEntity(final long id) {
        return session(id);
    }

    @Test
    void findByUserReturnsSessionsBelongingToGivenUser() {
        // Arrange
        final Session first = session(1L, user(7L));
        final Session second = session(2L, user(7L));
        final QueryStub<Session, Session> stub = this.stubEntityQuery(List.of(first, second));
        final JpaSessionRepositoryReader sessionReader = (JpaSessionRepositoryReader) this.reader();

        // Act
        final List<Session> sessions = sessionReader.findByUser(7L);

        // Assert
        assertEquals(List.of(first, second), sessions);
        verify(this.criteriaBuilder()).equal(stub.root().get("user").get("id"), 7L);
    }

    @Test
    void findByUserReturnsEmptyListWhenUserHasNoSessions() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaSessionRepositoryReader sessionReader = (JpaSessionRepositoryReader) this.reader();

        // Act
        final List<Session> sessions = sessionReader.findByUser(7L);

        // Assert
        assertTrue(sessions.isEmpty());
    }

}
