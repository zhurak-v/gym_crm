package com.zhurakv.gym_crm.infrastructure.configurations.application;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationContextTest {

    @Test
    void applicationContextLoadsFromApplicationConfiguration() {
        // Arrange
        final AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext();

        context.getEnvironment()
                .getPropertySources()
                .addFirst(new MapPropertySource(
                        "test",
                        Map.of("app.seed.enabled", "false")
                ));

        context.register(ApplicationConfiguration.class);

        // Act
        assertDoesNotThrow(context::refresh);

        // Assert
        try (context) {
            assertTrue(context.isActive());
        }
    }

}
