package com.zhurakv.gym_crm.health;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.List;

@Component
public class IdentifierSequenceHealthIndicator implements HealthIndicator {

    private static final String SQL = "SELECT last_id FROM identifier_sequence WHERE id = TRUE";

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public IdentifierSequenceHealthIndicator(final DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public Health health() {
        try {
            final List<Long> lastIds = this.jdbcTemplate.queryForList(SQL, Long.class);

            if (lastIds.isEmpty()) {
                return Health.down()
                        .withDetail("reason", "Identifier sequence row is missing")
                        .build();
            }

            return Health.up()
                    .withDetail("lastId", lastIds.getFirst())
                    .build();
        } catch (final DataAccessException exception) {
            return Health.down(exception).build();
        }
    }

}
