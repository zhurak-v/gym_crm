package com.zhurakv.gym_crm.repositories.impl.seeders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public final class SeederRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(SeederRunner.class);

    private final Map<String, Seeder> seeders;
    private final SeedProperties properties;
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    public SeederRunner(final List<Seeder> seeders, final SeedProperties properties) {
        this.seeders = seeders.stream()
                .collect(Collectors.toUnmodifiableMap(Seeder::name, Function.identity()));
        this.properties = properties;
        this.validateSteps();
    }

    @EventListener
    public void seedAll(final ContextRefreshedEvent event) {
        if (!this.properties.enabled() || !this.initialized.compareAndSet(false, true)) {
            return;
        }

        LOGGER.info("Starting {} seeders", this.properties.steps().size());

        this.properties.steps().forEach(step -> {
            LOGGER.info("Seeding '{}' from '{}'", step.name(), step.path());
            this.seeders.get(step.name()).seed(step.path());
        });
    }

    private void validateSteps() {
        this.properties.steps().stream()
                .map(SeedProperties.Step::name)
                .filter(name -> !this.seeders.containsKey(name))
                .findFirst()
                .ifPresent(name -> {
                    throw new IllegalStateException("Unknown seeder: " + name);
                });
    }
}