package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Common behavior every {@link RepositoryWriter} implementation must satisfy.
 * <p>
 * Two relations between entities are supported:
 * <ul>
 *     <li>Inheritance: writers of subtype entities keep the storages of their parent types in sync
 *     (the same instance is stored under the same id). Parent storages are declared via
 *     {@link #parentReaders()}, and deleting the entity also removes it from them.</li>
 *     <li>Composition: writers of entities that contain other entities upsert those nested entities
 *     into their own storages. Nested entities are declared via {@link #nested()}, and deleting
 *     the owner never deletes them.</li>
 * </ul>
 *
 * @param <E> entity type served by the writer under test
 */
public abstract class InMemoryRepositoryWriterContract<E extends Entity<Long>>
        extends InMemoryRepositoryTestSupport {

    /**
     * Describes where a nested entity of an owner {@code T} must be visible.
     */
    public record Nested<T, N extends Entity<Long>>(
            Function<T, N> extractor,
            RepositoryReader<Long, N> reader
    ) {

        void assertStored(final T owner) {
            final N expected = this.extractor().apply(owner);
            assertSame(expected, this.reader().find(expected.id()).orElseThrow());
        }

        void assertAbsent(final T owner) {
            final N nested = this.extractor().apply(owner);
            assertFalse(this.reader().exists(nested.id()));
        }

    }

    protected abstract RepositoryWriter<Long, E> writer();

    protected abstract RepositoryReader<Long, E> reader();

    protected abstract Class<E> expectedEntityType();

    protected abstract E newEntity(long id);

    protected List<Nested<E, ?>> nested() {
        return List.of();
    }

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
    void deleteArchivesOnlyTargetEntityAndReturnsIt() {
        // Arrange
        final E entity = this.newEntity(1L);
        this.writer().save(entity);
        this.writer().save(this.newEntity(2L));

        // Act
        final E deleted = this.writer().delete(1L);

        // Assert
        assertSame(entity, deleted);
        assertEquals(RecordState.ARCHIVED, deleted.state());
        assertTrue(this.reader().archived(1L));
        assertFalse(this.reader().archived(2L));
        assertEquals(2L, this.reader().count());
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

    // ---- Inheritance: parent storages ----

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

    // ---- Composition: nested entities ----

    @Test
    void saveStoresNestedEntitiesInTheirStorages() {
        // Arrange
        final E entity = this.newEntity(1L);

        // Act
        this.writer().save(entity);

        // Assert
        this.nested().forEach(nested -> nested.assertStored(entity));
    }

    @Test
    void saveWithDuplicateIdDoesNotOverwriteNestedEntities() {
        // Arrange
        final E original = this.newEntity(1L);
        this.writer().save(original);
        final E duplicate = this.newEntity(1L);

        // Act
        assertThrows(ConflictException.class, () -> this.writer().save(duplicate));

        // Assert
        this.nested().forEach(nested -> nested.assertStored(original));
    }

    @Test
    void updateReplacesNestedEntitiesInTheirStorages() {
        // Arrange
        this.writer().save(this.newEntity(1L));
        final E updated = this.newEntity(1L);

        // Act
        this.writer().update(updated);

        // Assert
        this.nested().forEach(nested -> nested.assertStored(updated));
    }

    @Test
    void updateOfMissingEntityDoesNotCreateNestedEntities() {
        // Arrange
        final E missing = this.newEntity(1L);

        // Act
        assertThrows(NotFoundException.class, () -> this.writer().update(missing));

        // Assert
        this.nested().forEach(nested -> nested.assertAbsent(missing));
    }

    @Test
    void deleteKeepsNestedEntities() {
        // Arrange
        final E entity = this.newEntity(1L);
        this.writer().save(entity);

        // Act
        this.writer().delete(1L);

        // Assert
        this.nested().forEach(nested -> nested.assertStored(entity));
    }

    private String expectedMessage(final long id, final String reason) {
        return String.format("%s with id '%d' %s", this.expectedEntityType().getSimpleName(), id, reason);
    }

}