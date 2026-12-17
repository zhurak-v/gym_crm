package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.services.auth.SessionService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class SessionCleanupWorker {

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionCleanupWorker.class);

    private final SessionService sessionService;
    private final Duration interval;
    private ScheduledExecutorService executor;

    @Autowired
    public SessionCleanupWorker(
            final SessionService sessionService,
            @Value("${app.auth.session.cleanup-interval:PT1M}") final String interval
    ) {
        this.sessionService = sessionService;
        this.interval = Duration.parse(interval);
    }

    @PostConstruct
    public void start() {
        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            final Thread thread = new Thread(runnable, "session-cleanup");
            thread.setDaemon(true);
            return thread;
        });
        this.executor.scheduleWithFixedDelay(
                this::cleanup, this.interval.toMillis(),
                this.interval.toMillis(), TimeUnit.MILLISECONDS
        );
    }

    @PreDestroy
    public void stop() {
        if (this.executor != null) {
            this.executor.shutdownNow();
        }
    }

    void cleanup() {
        try {
            final int removed = this.sessionService.deleteExpired();
            if (removed > 0) {
                LOGGER.info("Removed {} expired sessions", removed);
            }
        } catch (final RuntimeException exception) {
            LOGGER.error("Session cleanup failed", exception);
        }
    }

}
