package com.zhurakv.gym_crm.infrastructure.configurations.application;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationContextTest {

    @Test
    void applicationContextLoadsFromApplicationConfiguration() {
        // Arrange
        final Class<?> configurationClass = ApplicationConfiguration.class;

        // Act
        final AnnotationConfigApplicationContext context = assertDoesNotThrow(
                () -> new AnnotationConfigApplicationContext(configurationClass)
        );

        // Assert
        try (context) {
            assertTrue(context.isActive());
        }
    }

}
