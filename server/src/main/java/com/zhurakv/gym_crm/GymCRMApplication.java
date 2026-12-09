package com.zhurakv.gym_crm;

import com.zhurakv.gym_crm.infrastructure.configurations.application.ApplicationConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class GymCRMApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(GymCRMApplication.class);

    public static void main(final String[] args) {
        try (var context = new AnnotationConfigApplicationContext(ApplicationConfiguration.class)) {
            LOGGER.info("Gym CRM started");
        }
    }

}
