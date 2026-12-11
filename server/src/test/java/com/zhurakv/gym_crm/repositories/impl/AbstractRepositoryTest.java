package com.zhurakv.gym_crm.repositories.impl;

import com.zhurakv.gym_crm.models.entities.user.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbstractRepositoryTest {

    @Test
    void exposesIdAndEntityTypesPassedToConstructor() {
        // Arrange
        final AbstractRepository<Long, User> repository =
                new AbstractRepository<>(Long.class, User.class) {
                };

        // Act
        final Class<Long> idType = repository.idType();
        final Class<User> entityType = repository.entityType();

        // Assert
        assertEquals(Long.class, idType);
        assertEquals(User.class, entityType);
    }

}
