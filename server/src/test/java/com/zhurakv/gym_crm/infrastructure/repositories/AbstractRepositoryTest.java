package com.zhurakv.gym_crm.infrastructure.repositories;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbstractRepositoryTest {

    @Test
    void exposesIdAndEntityTypesPassedToConstructor() {
        // Arrange
        final AbstractRepository<Long, Permission> repository =
                new AbstractRepository<>(Long.class, Permission.class) {
                };

        // Act
        final Class<Long> idType = repository.idType();
        final Class<Permission> entityType = repository.entityType();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(Permission.class, entityType);
    }

}
