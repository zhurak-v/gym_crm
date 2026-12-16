package com.zhurakv.gym_crm.repositories.impl.jpa;

import com.zhurakv.gym_crm.models.entities.Entity;
import com.zhurakv.gym_crm.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Common behavior every {@link JpaRepositoryWriter} implementation must satisfy.
 *
 * @param <E> entity type served by the writer under test
 */
@ExtendWith(MockitoExtension.class)
public abstract class JpaRepositoryWriterContract<E extends Entity<Long>> {

    private EntityManager entityManager;
    private CriteriaBuilder criteriaBuilder;
    private JpaRepositoryWriter<Long, E> writer;

    @BeforeEach
    void setUpJpaWriter() {
        this.entityManager = mock(EntityManager.class);
        this.criteriaBuilder = mock(CriteriaBuilder.class);
        lenient().when(this.entityManager.getCriteriaBuilder()).thenReturn(this.criteriaBuilder);
        this.writer = this.createWriter(this.entityManager);
    }

    protected abstract JpaRepositoryWriter<Long, E> createWriter(EntityManager entityManager);

    protected abstract Class<E> expectedEntityType();

    protected abstract E newEntity(long id);

    @Test
    void exposesLongIdTypeAndExpectedEntityType() {
        // Act
        final Class<Long> idType = this.writer.idType();
        final Class<E> entityType = this.writer.entityType();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(this.expectedEntityType(), entityType);
    }

    @Test
    void savePersistsAndFlushesEntityWhenIdDoesNotExist() {
        // Arrange
        final E entity = this.newEntity(1L);
        this.stubContainsCount(0L);

        // Act
        final E saved = this.writer.save(entity);

        // Assert
        assertSame(entity, saved);
        verify(this.entityManager).persist(entity);
        verify(this.entityManager).flush();
    }

    @Test
    void saveThrowsConflictAndDoesNotPersistWhenIdAlreadyExists() {
        // Arrange
        final E duplicate = this.newEntity(1L);
        this.stubContainsCount(1L);

        // Act
        final ConflictException exception = assertThrows(
                ConflictException.class,
                () -> this.writer.save(duplicate)
        );

        // Assert
        assertEquals("CONFLICT", exception.code());
        assertEquals(this.expectedMessage(1L, "already exists"), exception.getMessage());
        verify(this.entityManager, never()).persist(any());
        verify(this.entityManager, never()).flush();
    }

    @Test
    void updateSetsUpdatedAtMergesAndFlushesWhenEntityExists() {
        // Arrange
        final E entity = this.newEntity(1L);
        final E merged = this.newEntity(1L);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(entity);
        when(this.entityManager.merge(entity)).thenReturn(merged);

        // Act
        final E result = this.writer.update(entity);

        // Assert
        assertSame(merged, result);
        assertTrue(entity.updatedAt().isPresent());
        verify(this.entityManager).merge(entity);
        verify(this.entityManager).flush();
    }

    @Test
    void updateThrowsNotFoundAndDoesNotMergeWhenEntityDoesNotExist() {
        // Arrange
        final E missing = this.newEntity(1L);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(null);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.writer.update(missing)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals(this.expectedMessage(1L, "does not exist"), exception.getMessage());
        verify(this.entityManager, never()).merge(any());
        verify(this.entityManager, never()).flush();
    }

    @Test
    void archiveSetsStateToArchivedAndUpdatesEntityWhenActive() {
        // Arrange
        final E entity = this.newEntity(1L);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(entity);
        when(this.entityManager.merge(entity)).thenReturn(entity);

        // Act
        final E archived = this.writer.archive(1L);

        // Assert
        assertSame(entity, archived);
        assertEquals(RecordState.ARCHIVED, entity.state());
        assertTrue(entity.updatedAt().isPresent());
        verify(this.entityManager).merge(entity);
        verify(this.entityManager).flush();
    }

    @Test
    void archiveThrowsConflictWhenEntityIsAlreadyArchived() {
        // Arrange
        final E entity = this.newEntity(1L);
        entity.setState(RecordState.ARCHIVED);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(entity);

        // Act
        final ConflictException exception = assertThrows(
                ConflictException.class,
                () -> this.writer.archive(1L)
        );

        // Assert
        assertEquals("CONFLICT", exception.code());
        assertEquals(this.expectedMessage(1L, "is already archived"), exception.getMessage());
        verify(this.entityManager, never()).merge(any());
    }

    @Test
    void archiveThrowsNotFoundWhenEntityDoesNotExist() {
        // Arrange
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(null);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.writer.archive(1L)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals(this.expectedMessage(1L, "does not exist"), exception.getMessage());
        verify(this.entityManager, never()).merge(any());
    }

    @Test
    void deleteRemovesAndFlushesEntityWhenItExists() {
        // Arrange
        final E entity = this.newEntity(1L);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(entity);

        // Act
        final E deleted = this.writer.delete(1L);

        // Assert
        assertSame(entity, deleted);
        verify(this.entityManager).remove(entity);
        verify(this.entityManager).flush();
    }

    @Test
    void deleteThrowsNotFoundAndDoesNotRemoveWhenEntityDoesNotExist() {
        // Arrange
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(null);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.writer.delete(1L)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals(this.expectedMessage(1L, "does not exist"), exception.getMessage());
        verify(this.entityManager, never()).remove(any());
        verify(this.entityManager, never()).flush();
    }

    @SuppressWarnings("unchecked")
    private void stubContainsCount(final long count) {
        final CriteriaQuery<Long> query = mock(CriteriaQuery.class, Answers.RETURNS_SELF);
        final Root<E> root = mock(Root.class);
        final Path<Object> path = mock(Path.class, Answers.RETURNS_SELF);
        final TypedQuery<Long> typedQuery = mock(TypedQuery.class, Answers.RETURNS_SELF);

        when(root.get(anyString())).thenReturn(path);
        when(this.criteriaBuilder.createQuery(Long.class)).thenReturn(query);
        when(query.from(this.expectedEntityType())).thenReturn(root);
        when(this.entityManager.createQuery(query)).thenReturn(typedQuery);
        when(typedQuery.getSingleResult()).thenReturn(count);
    }

    private String expectedMessage(final long id, final String reason) {
        return String.format("%s with id '%d' %s", this.expectedEntityType().getSimpleName(), id, reason);
    }

}
