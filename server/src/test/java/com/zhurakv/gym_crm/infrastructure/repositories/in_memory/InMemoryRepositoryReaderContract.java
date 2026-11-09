package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Common behavior every {@link RepositoryReader} implementation must satisfy.
 *
 * @param <E> entity type served by the reader under test
 */
public abstract class InMemoryRepositoryReaderContract<E extends Entity<Long>>
        extends InMemoryRepositoryTestSupport {

    protected abstract RepositoryReader<Long, E> reader();

    protected abstract Class<? super E> expectedEntityType();

    protected abstract E newEntity(long id);

    protected abstract void persist(E entity);

    @Test
    void exposesLongIdTypeAndExpectedEntityType() {
        // Act
        final Class<Long> idType = this.reader().idType();
        final Class<E> entityType = this.reader().entityType();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(this.expectedEntityType(), entityType);
    }

    @Test
    void findReturnsPersistedEntityWhenIdExists() {
        // Arrange
        final E entity = this.newEntity(1L);
        this.persist(entity);

        // Act
        final Optional<E> found = this.reader().find(1L);

        // Assert
        assertSame(entity, found.orElseThrow());
    }

    @Test
    void findReturnsEmptyWhenIdIsMissing() {
        // Arrange
        this.persist(this.newEntity(1L));

        // Act
        final Optional<E> found = this.reader().find(2L);

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void existsReturnsTrueWhenEntityIsPersisted() {
        // Arrange
        this.persist(this.newEntity(1L));

        // Act
        final boolean exists = this.reader().exists(1L);

        // Assert
        assertTrue(exists);
    }

    @Test
    void existsReturnsFalseWhenEntityIsMissing() {
        // Arrange
        this.persist(this.newEntity(1L));

        // Act
        final boolean exists = this.reader().exists(2L);

        // Assert
        assertFalse(exists);
    }

    @Test
    void countReturnsZeroWhenStorageIsEmpty() {
        // Act
        final long count = this.reader().count();

        // Assert
        assertEquals(0L, count);
    }

    @Test
    void countReturnsNumberOfPersistedEntities() {
        // Arrange
        this.persist(this.newEntity(1L));
        this.persist(this.newEntity(2L));
        this.persist(this.newEntity(3L));

        // Act
        final long count = this.reader().count();

        // Assert
        assertEquals(3L, count);
    }

    @Test
    void findAllReturnsEmptyListWhenStorageIsEmpty() {
        // Act
        final List<E> entities = this.reader().findAll(all());

        // Assert
        assertTrue(entities.isEmpty());
    }

    @Test
    void findAllWithoutSorterReturnsEntitiesInWriteOrder() {
        // Arrange
        final E third = this.newEntity(3L);
        final E first = this.newEntity(1L);
        final E second = this.newEntity(2L);
        this.persist(third);
        this.persist(first);
        this.persist(second);

        // Act
        final List<E> entities = this.reader().findAll(all());

        // Assert
        assertEquals(List.of(third, first, second), entities);
    }

    @Test
    void findAllReturnsOnlyEntitiesWithinOffsetAndLength() {
        // Arrange
        final E first = this.newEntity(1L);
        final E second = this.newEntity(2L);
        final E third = this.newEntity(3L);
        final E fourth = this.newEntity(4L);
        List.of(first, second, third, fourth).forEach(this::persist);

        // Act
        final List<E> entities = this.reader().findAll(page(1, 2));

        // Assert
        assertEquals(List.of(second, third), entities);
    }

    @Test
    void findAllReturnsEmptyListWhenOffsetExceedsSize() {
        // Arrange
        this.persist(this.newEntity(1L));

        // Act
        final List<E> entities = this.reader().findAll(page(5, 10));

        // Assert
        assertTrue(entities.isEmpty());
    }

    @Test
    void findAllWithSorterReturnsAllEntitiesInSortedOrder() {
        // Arrange
        final E first = this.newEntity(1L);
        final E second = this.newEntity(2L);
        final E third = this.newEntity(3L);
        List.of(second, first, third).forEach(this::persist);
        final Comparator<E> byIdDescending = Comparator.comparing(E::id, Comparator.reverseOrder());

        // Act
        final List<E> entities = this.reader().findAll(all(), byIdDescending);

        // Assert
        assertEquals(List.of(third, second, first), entities);
    }

    @Test
    void findAllWithSorterSortsBeforeApplyingPagination() {
        // Arrange
        final E first = this.newEntity(1L);
        final E second = this.newEntity(2L);
        final E third = this.newEntity(3L);
        List.of(second, first, third).forEach(this::persist);
        final Comparator<E> byIdDescending = Comparator.comparing(E::id, Comparator.reverseOrder());

        // Act
        final List<E> entities = this.reader().findAll(page(1, 1), byIdDescending);

        // Assert
        assertEquals(List.of(second), entities);
    }

}
