package com.zhurakv.gym_crm.repositories.impl.jpa;

import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class JpaRepositoryTest {

    @Test
    void exposesIdTypeEntityTypeAndEntityManagerPassedToConstructor() {
        // Arrange
        final EntityManager entityManager = mock(EntityManager.class);
        final JpaRepository<Long, User> repository =
                new JpaRepository<>(Long.class, User.class, entityManager) {
                };

        // Act
        final Class<Long> idType = repository.idType();
        final Class<User> entityType = repository.entityType();
        final EntityManager resolvedEntityManager = repository.entityManager();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(User.class, entityType);
        assertSame(entityManager, resolvedEntityManager);
    }

    @Test
    void constructorThrowsNullPointerExceptionWhenEntityManagerIsNull() {
        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> new JpaRepository<>(Long.class, User.class, null) {
                }
        );
    }

}
