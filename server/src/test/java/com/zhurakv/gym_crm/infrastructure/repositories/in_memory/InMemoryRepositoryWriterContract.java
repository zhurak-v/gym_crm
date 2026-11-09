package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Common behavior every {@link RepositoryWriter} implementation must satisfy.
 * <p>
 * Writers of subtype entities also keep the storages of their parent types in sync
 * (e.g. a saved {@code Trainer} is visible as an {@code Employee} and a {@code User}).
 * Such parent storages are declared via {@link #parentReaders()}.
 *
 * @param <E> entity type served by the writer under test
 */
public abstract class InMemoryRepositoryWriterContract<E extends Entity<Long>>
        extends InMemoryRepositoryTestSupport {

    protected abstract RepositoryWriter<Long, E> writer();

    protected abstract RepositoryReader<Long, E> reader();

    protected abstract Class<E> expectedEntityType();

    protected abstract E newEntity(long id);

    protected List<RepositoryReader<Long, ?>> parentReaders() {
        return List.of();
    }

    @Test
    void exposesLongIdTypeAndExpectedEntityType() {
        // Act
        final Class<Long> idType = this.writer().idType();
        final Class<E> entityType = this.writer().entityType();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(this.expectedEntityType(), entityType);
    }

    @Test
    void saveStoresNewEntityAndReturnsSameInstance() {
        // Arrange
        final E entity = this.newEntity(1L);

        // Act
        final E saved = this.writer().save(entity);

        // Assert
        assertSame(entity, saved);
        assertSame(entity, this.reader().find(1L).orElseThrow());
        assertEquals(1L, this.reader().count());
    }

    @Test
    void saveThrowsConflictAndKeepsOriginalEntityWhenIdAlreadyExists() {
        // Arrange
        final E original = this.newEntity(1L);
        this.writer().save(original);
        final E duplicate = this.newEntity(1L);

        // Act
        final ConflictException exception = assertThrows(
                ConflictException.class,
                () -> this.writer().save(duplicate)
        );

        // Assert
        assertEquals("CONFLICT", exception.code());
        assertEquals(this.expectedMessage(1L, "already exists"), exception.getMessage());
        assertSame(original, this.reader().find(1L).orElseThrow());
        assertEquals(1L, this.reader().count());
    }

    @Test
    void updateReplacesExistingEntityAndReturnsNewInstance() {
        // Arrange
        this.writer().save(this.newEntity(1L));
        final E updated = this.newEntity(1L);

        // Act
        final E result = this.writer().update(updated);

        // Assert
        assertSame(updated, result);
        assertSame(updated, this.reader().find(1L).orElseThrow());
        assertEquals(1L, this.reader().count());
    }

    @Test
    void updateThrowsNotFoundAndDoesNotStoreEntityWhenIdIsMissing() {
        // Arrange
        final E missing = this.newEntity(1L);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.writer().update(missing)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals(this.expectedMessage(1L, "does not exist"), exception.getMessage());
        assertFalse(this.reader().exists(1L));
    }

    @Test
    void updateMovesEntityToEndOfWriteOrder() {
        // Arrange
        final E first = this.newEntity(1L);
        final E second = this.newEntity(2L);
        this.writer().save(first);
        this.writer().save(second);
        final E updatedFirst = this.newEntity(1L);

        // Act
        this.writer().update(updatedFirst);

        // Assert
        final List<E> entities = this.reader().findAll(all());
        assertEquals(List.of(second, updatedFirst), entities);
        assertSame(updatedFirst, entities.get(1));
    }

    @Test
    void deleteRemovesOnlyTargetEntityAndReturnsIt() {
        // Arrange
        final E entity = this.newEntity(1L);
        this.writer().save(entity);
        this.writer().save(this.newEntity(2L));

        // Act
        final E deleted = this.writer().delete(1L);

        // Assert
        assertSame(entity, deleted);
        assertFalse(this.reader().exists(1L));
        assertTrue(this.reader().exists(2L));
        assertEquals(1L, this.reader().count());
    }

    @Test
    void deleteThrowsNotFoundWhenIdIsMissing() {
        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.writer().delete(1L)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals(this.expectedMessage(1L, "does not exist"), exception.getMessage());
    }

    @Test
    void saveStoresEntityInParentStorages() {
        // Arrange
        final E entity = this.newEntity(1L);

        // Act
        this.writer().save(entity);

        // Assert
        this.parentReaders().forEach(parent -> assertSame(entity, parent.find(1L).orElseThrow()));
    }

    @Test
    void saveWithDuplicateIdDoesNotOverwriteParentStorages() {
        // Arrange
        final E original = this.newEntity(1L);
        this.writer().save(original);
        final E duplicate = this.newEntity(1L);

        // Act
        assertThrows(ConflictException.class, () -> this.writer().save(duplicate));

        // Assert
        this.parentReaders().forEach(parent -> assertSame(original, parent.find(1L).orElseThrow()));
    }

    @Test
    void updateReplacesEntityInParentStorages() {
        // Arrange
        this.writer().save(this.newEntity(1L));
        final E updated = this.newEntity(1L);

        // Act
        this.writer().update(updated);

        // Assert
        this.parentReaders().forEach(parent -> assertSame(updated, parent.find(1L).orElseThrow()));
    }

    @Test
    void updateOfMissingEntityDoesNotCreateEntryInParentStorages() {
        // Arrange
        final E missing = this.newEntity(1L);

        // Act
        assertThrows(NotFoundException.class, () -> this.writer().update(missing));

        // Assert
        this.parentReaders().forEach(parent -> assertFalse(parent.exists(1L)));
    }

    @Test
    void deleteRemovesEntityFromParentStorages() {
        // Arrange
        this.writer().save(this.newEntity(1L));

        // Act
        this.writer().delete(1L);

        // Assert
        this.parentReaders().forEach(parent -> assertFalse(parent.exists(1L)));
    }

    private String expectedMessage(final long id, final String reason) {
        return String.format("%s with id '%d' %s", this.expectedEntityType().getSimpleName(), id, reason);
    }

}
