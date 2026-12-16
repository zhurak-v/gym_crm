package com.zhurakv.gym_crm.services.generator.id.impl;

import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcLongIdentifierGenerator implements IdentifierGenerator<Long> {

    private static final String SQL = """
       SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
    
       UPDATE identifier_sequence
       SET last_id = last_id + 1
       WHERE id = TRUE
       RETURNING last_id;
    """;

    private final DataSource dataSource;

    public JdbcLongIdentifierGenerator(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Long generate() {
        try (final Connection connection = this.dataSource.getConnection();
             final PreparedStatement statement = connection.prepareStatement(SQL);
             final ResultSet resultSet = statement.executeQuery()
        ) {
            if (!resultSet.next()) {
                throw new SQLException("Failed to generate identifier");
            }

            return resultSet.getLong("last_id");
        } catch (final SQLException exception) {
            throw new IllegalStateException("Failed to generate identifier", exception);
        }
    }
}