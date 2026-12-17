package com.zhurakv.gym_crm;

import com.zhurakv.gym_crm.configurations.application.ApplicationConfiguration;
import com.zhurakv.gym_crm.configurations.web.TomcatServer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class CoreApplication {

    private static final int PORT = 8080;

    public static void main(final String[] args) throws Exception {
        try (final var context = new AnnotationConfigApplicationContext(ApplicationConfiguration.class)) {
            new TomcatServer(PORT, context).start();
        }
    }

}
