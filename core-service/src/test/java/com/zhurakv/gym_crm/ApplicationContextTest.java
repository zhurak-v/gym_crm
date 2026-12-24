package com.zhurakv.gym_crm;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Loads the full application context. Like before the migration to Spring Boot, this requires a reachable
 * PostgreSQL, because Liquibase and Hibernate schema validation run on startup (POSTGRES_* variables).
 */
@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class ApplicationContextTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextStartsWithWebLayerAndLoggingFilter() {
        assertTrue(this.context.containsBean("dispatcherServlet"));
        assertTrue(this.context.containsBean("transactionLoggingFilter"));
    }

}
