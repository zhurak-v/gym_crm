package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.auth.BruteForceRecord;
import com.zhurakv.gym_crm.services.auth.BruteForceProtectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.TreeSet;

@Service
public class DefaultBruteForceProtectionService implements BruteForceProtectionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultBruteForceProtectionService.class);

    private static final Comparator<BruteForceRecord> BY_EXPIRY_COMPARATOR =
            Comparator.comparing(BruteForceRecord::expiresAt)
                    .thenComparing(record -> record.ipAddress().getHostAddress());

    private final Map<InetAddress, BruteForceRecord> records;
    private final NavigableSet<BruteForceRecord> byExpiry;
    private final int maxAttempts;
    private final Duration lockDuration;

    public DefaultBruteForceProtectionService(
            @Value("${app.auth.brute-force.max-attempts}") final int maxAttempts,
            @Value("${app.auth.brute-force.lock-duration}") final String lockDuration
    ) {
        this.records = new HashMap<>();
        this.byExpiry = new TreeSet<>(BY_EXPIRY_COMPARATOR);
        this.maxAttempts = maxAttempts;
        this.lockDuration = Duration.parse(lockDuration);
    }

    @Override
    public void recordFailedAttempt(final InetAddress ipAddress) {
        final Instant now = Instant.now();

        final BruteForceRecord current = this.records.get(ipAddress);

        final BruteForceRecord updated =
                (current == null || !current.expiresAt().isAfter(now))
                        ? new BruteForceRecord(ipAddress, now, this.lockDuration, 1)
                        : new BruteForceRecord(ipAddress, current.firstRequestAt(), current.lockDuration(), current.attempts() + 1);

        this.store(updated);
    }

    @Override
    public void resetFailedAttempts(final InetAddress ipAddress) {
        final BruteForceRecord removed = records.remove(ipAddress);
        if (removed != null) {
            this.byExpiry.remove(removed);
        }
    }

    @Override
    public boolean blocked(final InetAddress ipAddress) {
        return this.blockedUntil(ipAddress).isPresent();
    }

    @Override
    public Optional<Instant> blockedUntil(final InetAddress ipAddress) {
        final Instant now = Instant.now();
        final BruteForceRecord record = this.records.get(ipAddress);
        if (record == null || record.attempts() < this.maxAttempts || !record.expiresAt().isAfter(now)) {
            return Optional.empty();
        }
        return Optional.of(record.expiresAt());
    }

    private void store(final BruteForceRecord record) {
        final BruteForceRecord old = this.records.put(record.id(), record);
        if (old != null) {
            this.byExpiry.remove(old);
        }
        this.byExpiry.add(record);
    }

    @Scheduled(fixedDelayString = "${app.auth.brute-force.cleanup-interval:PT1M}")
    void cleanup() {
        try {
            final Instant now = Instant.now();
            int removed = 0;

            while (!this.byExpiry.isEmpty() && !this.byExpiry.first().expiresAt().isAfter(now)) {
                final BruteForceRecord expired = this.byExpiry.pollFirst();
                this.records.remove(expired.id(), expired);
                removed++;
            }
            if (removed > 0) {
                LOGGER.info("Removed {} expired brute-force records", removed);
            }
        } catch (final RuntimeException exception) {
            LOGGER.error("Cleanup failed", exception);
        }
    }

}