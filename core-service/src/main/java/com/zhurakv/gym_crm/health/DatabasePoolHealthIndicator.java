package com.zhurakv.gym_crm.health;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class DatabasePoolHealthIndicator implements HealthIndicator {

    private final HikariDataSource dataSource;

    @Autowired
    public DatabasePoolHealthIndicator(final HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        final HikariPoolMXBean pool = this.dataSource.getHikariPoolMXBean();

        if (pool == null) {
            return Health.unknown()
                    .withDetail("reason", "Connection pool is not initialized")
                    .build();
        }

        final int active = pool.getActiveConnections();
        final int idle = pool.getIdleConnections();
        final int total = pool.getTotalConnections();
        final int waiting = pool.getThreadsAwaitingConnection();
        final int maximum = this.dataSource.getMaximumPoolSize();

        final Health.Builder health = waiting > 0 && idle == 0
                ? Health.down()
                : Health.up();

        return health
                .withDetail("activeConnections", active)
                .withDetail("idleConnections", idle)
                .withDetail("totalConnections", total)
                .withDetail("threadsAwaitingConnection", waiting)
                .withDetail("maximumPoolSize", maximum)
                .build();
    }

}