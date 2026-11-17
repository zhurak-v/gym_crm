package com.zhurakv.gym_crm.infrastructure.services.application;

import com.zhurakv.gym_crm.infrastructure.configurations.application.ApplicationConfiguration;
import com.zhurakv.gym_crm.infrastructure.configurations.logging.LoggingConfiguration;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.concurrent.atomic.AtomicBoolean;

public class ApplicationRunner {

    private final AtomicBoolean running;
    private final Class<?> configClass;

    private static final class ApplicationRunnerHolder {
        private static final ApplicationRunner INSTANCE = new ApplicationRunner();
    }

    private ApplicationRunner () {
        this.running = new AtomicBoolean(false);
        this.configClass = ApplicationConfiguration.class;
    }

    public static void run(final String[] args, final Class<?> target) {
        final ApplicationRunner runner = ApplicationRunnerHolder.INSTANCE;

        if (!runner.running.compareAndSet(false, true)) {
            throw new IllegalStateException("Application is already running");
        }

        try (final AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(runner.configClass)
        ) {
            runner.configureLogging(context);

            context.registerShutdownHook();
            context.start();
        } finally {
            runner.running.set(false);
        }
    }

    private void configureLogging(final AnnotationConfigApplicationContext context) {
        LoggingConfiguration.configure();
    }

}
