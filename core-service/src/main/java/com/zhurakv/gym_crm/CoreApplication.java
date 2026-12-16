package com.zhurakv.gym_crm;

import com.zhurakv.gym_crm.configurations.application.ApplicationConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class CoreApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(CoreApplication.class);

    public static void main(final String[] args) {
        try (final var context = new AnnotationConfigApplicationContext(ApplicationConfiguration.class)) {
            LOGGER.info("Core application started successfully.");
        }
    }

}
