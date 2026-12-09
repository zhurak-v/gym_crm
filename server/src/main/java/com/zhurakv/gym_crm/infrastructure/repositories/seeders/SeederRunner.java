package com.zhurakv.gym_crm.infrastructure.repositories.seeders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public final class SeederRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(SeederRunner.class);

    private final List<Seeder> seeders;
    private final boolean enabled;
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    public SeederRunner(
            final List<Seeder> seeders,
            @Value("${app.seed.enabled:true}") final boolean enabled
    ) {
        this.seeders = seeders;
        this.enabled = enabled;
    }

    @EventListener
    public void seedAll(final ContextRefreshedEvent event) {
        if (!this.enabled || !this.initialized.compareAndSet(false, true)) {
            return;
        }

        LOGGER.info("Starting {} seeders", this.seeders.size());
        this.seeders.forEach(Seeder::seed);
    }
}