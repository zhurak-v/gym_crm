package com.zhurakv.gym_crm.repositories.impl.jpa;

import com.zhurakv.gym_crm.models.entities.Entity;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.pagination.Pagination;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Common behavior every {@link JpaRepositoryReader} implementation must satisfy.
 *
 * @param <E> entity type served by the reader under test
 */
@ExtendWith(MockitoExtension.class)
public abstract class JpaRepositoryReaderContract<E extends Entity<Long>> {

    private record Page(long offset, int length) implements Pagination {
    }

    public record QueryStub<R, E>(
            CriteriaQuery<R> query,
            Root<E> root,
            TypedQuery<R> typedQuery
    ) {
    }

    private EntityManager entityManager;
    private CriteriaBuilder criteriaBuilder;
    private JpaRepositoryReader<Long, E> reader;

    @BeforeEach
    void setUpJpaReader() {
        this.entityManager = mock(EntityManager.class);
        this.criteriaBuilder = mock(CriteriaBuilder.class);
        lenient().when(this.entityManager.getCriteriaBuilder()).thenReturn(this.criteriaBuilder);
        this.reader = this.createReader(this.entityManager);
    }

    protected abstract JpaRepositoryReader<Long, E> createReader(EntityManager entityManager);

    protected abstract Class<E> expectedEntityType();

    protected abstract E newEntity(long id);

    protected final EntityManager entityManager() {
        return this.entityManager;
    }

    protected final CriteriaBuilder criteriaBuilder() {
        return this.criteriaBuilder;
    }

    protected final JpaRepositoryReader<Long, E> reader() {
        return this.reader;
    }

    protected static Pagination page(final long offset, final int length) {
        return new Page(offset, length);
    }

    protected static Pagination all() {
        return page(0, Integer.MAX_VALUE);
    }

    @SuppressWarnings("unchecked")
    protected final QueryStub<E, E> stubEntityQuery(final List<E> results) {
        final CriteriaQuery<E> query = mock(CriteriaQuery.class, Answers.RETURNS_SELF);
        final Root<E> root = this.mockRoot();
        final TypedQuery<E> typedQuery = mock(TypedQuery.class, Answers.RETURNS_SELF);

        when(this.criteriaBuilder.createQuery(this.expectedEntityType())).thenReturn(query);
        when(query.from(this.expectedEntityType())).thenReturn(root);
        when(this.entityManager.createQuery(query)).thenReturn(typedQuery);
        when(typedQuery.getResultList()).thenReturn(results);

        return new QueryStub<>(query, root, typedQuery);
    }

    @SuppressWarnings("unchecked")
    protected final QueryStub<Long, E> stubCountQuery(final long result) {
        final CriteriaQuery<Long> query = mock(CriteriaQuery.class, Answers.RETURNS_SELF);
        final Root<E> root = this.mockRoot();
        final TypedQuery<Long> typedQuery = mock(TypedQuery.class, Answers.RETURNS_SELF);

        when(this.criteriaBuilder.createQuery(Long.class)).thenReturn(query);
        when(query.from(this.expectedEntityType())).thenReturn(root);
        when(this.entityManager.createQuery(query)).thenReturn(typedQuery);
        when(typedQuery.getSingleResult()).thenReturn(result);

        return new QueryStub<>(query, root, typedQuery);
    }

    @SuppressWarnings("unchecked")
    protected final <T> Root<T> mockRoot() {
        final Root<T> root = mock(Root.class);
        final Path<Object> path = mock(Path.class, Answers.RETURNS_SELF);
        final Join<Object, Object> join = mock(Join.class, Answers.RETURNS_SELF);
        lenient().when(root.get(anyString())).thenReturn(path);
        lenient().when(root.join(anyString())).thenReturn(join);
        return root;
    }

    @Test
    void exposesLongIdTypeAndExpectedEntityType() {
        // Act
        final Class<Long> idType = this.reader.idType();
        final Class<E> entityType = this.reader.entityType();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(this.expectedEntityType(), entityType);
    }

    @Test
    void findReturnsEntityWhenEntityManagerFindsIt() {
        // Arrange
        final E entity = this.newEntity(1L);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(entity);

        // Act
        final Optional<E> found = this.reader.find(1L);

        // Assert
        assertSame(entity, found.orElseThrow());
    }

    @Test
    void findReturnsEmptyWhenEntityManagerReturnsNull() {
        // Arrange
        when(this.entityManager.find(this.expectedEntityType(), 2L)).thenReturn(null);

        // Act
        final Optional<E> found = this.reader.find(2L);

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void existsReturnsTrueWhenCountQueryReturnsPositiveCount() {
        // Arrange
        final QueryStub<Long, E> stub = this.stubCountQuery(1L);

        // Act
        final boolean exists = this.reader.exists(1L);

        // Assert
        assertTrue(exists);
        verify(this.criteriaBuilder).equal(stub.root().get("id"), 1L);
    }

    @Test
    void existsReturnsFalseWhenCountQueryReturnsZero() {
        // Arrange
        this.stubCountQuery(0L);

        // Act
        final boolean exists = this.reader.exists(2L);

        // Assert
        assertFalse(exists);
    }

    @Test
    void archivedReturnsTrueWhenEntityStateIsArchived() {
        // Arrange
        final E entity = this.newEntity(1L);
        entity.setState(RecordState.ARCHIVED);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(entity);

        // Act
        final boolean archived = this.reader.archived(1L);

        // Assert
        assertTrue(archived);
    }

    @Test
    void archivedReturnsFalseWhenEntityStateIsActive() {
        // Arrange
        final E entity = this.newEntity(1L);
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(entity);

        // Act
        final boolean archived = this.reader.archived(1L);

        // Assert
        assertFalse(archived);
    }

    @Test
    void archivedThrowsNotFoundWhenEntityDoesNotExist() {
        // Arrange
        when(this.entityManager.find(this.expectedEntityType(), 1L)).thenReturn(null);

        // Act
        final NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> this.reader.archived(1L)
        );

        // Assert
        assertEquals("NOT_FOUND", exception.code());
        assertEquals("Entity with id '1' does not exist", exception.getMessage());
    }

    @Test
    void findAllAppliesPaginationToTypedQueryAndReturnsResults() {
        // Arrange
        final E first = this.newEntity(1L);
        final E second = this.newEntity(2L);
        final QueryStub<E, E> stub = this.stubEntityQuery(List.of(first, second));

        // Act
        final List<E> entities = this.reader.findAll(page(1, 2));

        // Assert
        assertEquals(List.of(first, second), entities);
        verify(stub.typedQuery()).setFirstResult(1);
        verify(stub.typedQuery()).setMaxResults(2);
    }

    @Test
    void findAllWithSorterSortsAndPaginatesReturnedEntities() {
        // Arrange
        final E first = this.newEntity(1L);
        final E second = this.newEntity(2L);
        final E third = this.newEntity(3L);
        this.stubEntityQuery(List.of(second, first, third));
        final Comparator<E> byIdDescending = Comparator.comparing(E::id, Comparator.reverseOrder());

        // Act
        final List<E> entities = this.reader.findAll(page(1, 1), byIdDescending);

        // Assert
        assertEquals(List.of(second), entities);
    }

    @Test
    void countReturnsSingleResultFromCountQuery() {
        // Arrange
        this.stubCountQuery(4L);

        // Act
        final long count = this.reader.count();

        // Assert
        assertEquals(4L, count);
    }

}
