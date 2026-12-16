package com.zhurakv.gym_crm.repositories.auth.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.session;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemorySessionRepositoryReaderTest extends InMemoryRepositoryReaderContract<Session> {

    private final InMemorySessionRepositoryReader reader = new InMemorySessionRepositoryReader();
    private final InMemorySessionRepositoryWriter writer = new InMemorySessionRepositoryWriter();

    @Override
    protected RepositoryReader<Long, Session> reader() {
        return this.reader;
    }

    @Override
    protected Class<Session> expectedEntityType() {
        return Session.class;
    }

    @Override
    protected Session newEntity(final long id) {
        return session(id);
    }

    @Override
    protected void persist(final Session entity) {
        this.writer.save(entity);
    }

    @Test
    void findByUserReturnsSessionsBelongingToGivenUser() {
        // Arrange
        final User targetUser = user(1L);
        final User otherUser = user(2L);
        final Session first = session(1L, targetUser);
        final Session second = session(2L, targetUser);
        final Session foreign = session(3L, otherUser);
        this.writer.save(first);
        this.writer.save(second);
        this.writer.save(foreign);

        // Act
        final List<Session> sessions = this.reader.findByUser(1L);

        // Assert
        assertEquals(List.of(first, second), sessions);
    }

    @Test
    void findByUserReturnsEmptyListWhenUserHasNoSessions() {
        // Arrange
        this.writer.save(session(1L, user(2L)));

        // Act
        final List<Session> sessions = this.reader.findByUser(1L);

        // Assert
        assertTrue(sessions.isEmpty());
    }

    @Test
    void findByUserIgnoresSessionsWithoutUser() {
        // Arrange
        final User targetUser = user(1L);
        final Session matching = session(1L, targetUser);
        final Session withoutUser = new Session(
                2L,
                null,
                Instant.parse("2025-01-01T12:00:00Z")
        );
        this.writer.save(matching);
        this.writer.save(withoutUser);

        // Act
        final List<Session> sessions = this.reader.findByUser(1L);

        // Assert
        assertEquals(List.of(matching), sessions);
    }

}
