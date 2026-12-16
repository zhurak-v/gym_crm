package com.zhurakv.gym_crm.repositories.auth.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryTestSupport;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.session;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemorySessionRepositoryWriterTest extends InMemoryRepositoryTestSupport {

    private final InMemorySessionRepositoryWriter writer = new InMemorySessionRepositoryWriter();
    private final InMemorySessionRepositoryReader reader = new InMemorySessionRepositoryReader();

    @Test
    void exposesLongIdTypeAndSessionEntityType() {
        // Act
        final Class<Long> idType = this.writer.idType();
        final Class<Session> entityType = this.writer.entityType();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(Session.class, entityType);
    }

    @Test
    void saveStoresNewSessionAndReturnsSameInstance() {
        // Arrange
        final Session entity = session(1L);

        // Act
        final Session saved = this.writer.save(entity);

        // Assert
        assertSame(entity, saved);
        assertSame(entity, this.reader.find(1L).orElseThrow());
        assertEquals(1L, this.reader.count());
    }

    @Test
    void saveThrowsConflictAndKeepsOriginalSessionWhenIdAlreadyExists() {
        // Arrange
        final Session original = session(1L);
        this.writer.save(original);
        final Session duplicate = session(1L);

        // Act
        final ConflictException exception = assertThrows(
                ConflictException.class,
                () -> this.writer.save(duplicate)
        );

        // Assert
        assertEquals("CONFLICT", exception.code());
        assertEquals("Session with id '1' already exists", exception.getMessage());
        assertSame(original, this.reader.find(1L).orElseThrow());
        assertEquals(1L, this.reader.count());
    }

    @Test
    void updateReplacesExistingSessionAndMovesItToEndOfWriteOrder() {
        // Arrange
        final Session first = session(1L);
        final Session second = session(2L);
        this.writer.save(first);
        this.writer.save(second);
        final Session updatedFirst = session(1L);

        // Act
        final Session result = this.writer.update(updatedFirst);

        // Assert
        assertSame(updatedFirst, result);
        assertEquals(List.of(second, updatedFirst), this.reader.findAll(all()));
    }

    @Test
    void updateThrowsNotFoundWhenSessionDoesNotExist() {
        // Arrange
        final Session missing = session(1L);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.writer.update(missing)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals("Session with id '1' does not exist", exception.getMessage());
        assertFalse(this.reader.exists(1L));
    }

    @Test
    void archiveMarksSessionArchivedAndPersistsIt() {
        // Arrange
        final Session entity = session(1L);
        this.writer.save(entity);

        // Act
        final Session archived = this.writer.archive(1L);

        // Assert
        assertSame(entity, archived);
        assertEquals(RecordState.ARCHIVED, archived.state());
        assertTrue(this.reader.archived(1L));
    }

    @Test
    void archiveThrowsConflictWhenSessionIsAlreadyArchived() {
        // Arrange
        this.writer.save(session(1L));
        this.writer.archive(1L);

        // Act
        final ConflictException exception = assertThrows(
                ConflictException.class,
                () -> this.writer.archive(1L)
        );

        // Assert
        assertEquals("CONFLICT", exception.code());
        assertEquals("Session with id '1' is already archived", exception.getMessage());
    }

    @Test
    void deleteRemovesOnlyTargetSessionAndReturnsIt() {
        // Arrange
        final Session first = session(1L);
        final Session second = session(2L);
        this.writer.save(first);
        this.writer.save(second);

        // Act
        final Session deleted = this.writer.delete(1L);

        // Assert
        assertSame(first, deleted);
        assertFalse(this.reader.exists(1L));
        assertTrue(this.reader.exists(2L));
        assertEquals(1L, this.reader.count());
    }

    @Test
    void deleteThrowsNotFoundWhenSessionDoesNotExist() {
        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.writer.delete(1L)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals("Session with id '1' does not exist", exception.getMessage());
    }

}
