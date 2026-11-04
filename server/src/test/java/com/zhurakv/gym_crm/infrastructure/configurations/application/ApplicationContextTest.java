package com.zhurakv.gym_crm.infrastructure.configurations.application;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class ApplicationContextTest {

    @Test
    public void testApplicationContextLoads() {
        assertDoesNotThrow(() -> {
            try (final AnnotationConfigApplicationContext context =
                         new AnnotationConfigApplicationContext(ApplicationConfiguration.class)
            ) {
                // Context loaded successfully.
            }
        });
    }

}
