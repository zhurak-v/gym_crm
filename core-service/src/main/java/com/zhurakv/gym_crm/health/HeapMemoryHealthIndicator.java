package com.zhurakv.gym_crm.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;

@Component
public class HeapMemoryHealthIndicator implements HealthIndicator {

    private static final double MAX_USAGE_RATIO = 0.95;

    @Override
    public Health health() {
        final MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        final long used = heap.getUsed();
        final long maximum = heap.getMax() > 0 ? heap.getMax() : heap.getCommitted();
        final double ratio = (double) used / maximum;

        final Health.Builder health = ratio > MAX_USAGE_RATIO
                ? Health.down()
                : Health.up();

        return health
                .withDetail("usedBytes", used)
                .withDetail("maximumBytes", maximum)
                .withDetail("usageRatio", ratio)
                .build();
    }

}
