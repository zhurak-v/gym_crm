package com.zhurakv.gym_crm.infrastructure.repositories.seeders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public final class SeederRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(SeederRunner.class);

    private final List<Seeder> seeders;
    private final AtomicBoolean initialized;

    @Autowired
    public SeederRunner(final List<Seeder> seeders) {
        this.seeders = seeders;
        this.initialized = new AtomicBoolean(false);
    }

    @EventListener
    public void seedAll(final ContextRefreshedEvent event) {
        if (!this.initialized.compareAndSet(false, true)) {
            return;
        }
        LOGGER.info("Starting {} seeders", this.seeders.size());
        this.seeders.forEach(Seeder::seed);
    }
}
