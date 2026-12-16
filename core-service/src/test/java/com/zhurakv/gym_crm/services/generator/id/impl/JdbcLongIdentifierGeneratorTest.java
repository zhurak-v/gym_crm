package com.zhurakv.gym_crm.services.generator.id.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JdbcLongIdentifierGeneratorTest {

    @Mock
    private DataSource dataSource;
    @InjectMocks
    private JdbcLongIdentifierGenerator generator;

    @Test
    void generateReturnsIdentifierFromResultSetAndClosesResources() throws SQLException {
        // Arrange
        final Connection connection = mock(Connection.class);
        final PreparedStatement statement = mock(PreparedStatement.class);
        final ResultSet resultSet = mock(ResultSet.class);
        when(this.dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("last_id")).thenReturn(42L);

        // Act
        final Long id = this.generator.generate();

        // Assert
        assertEquals(42L, id);
        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void generateThrowsIllegalStateWhenResultSetIsEmpty() throws SQLException {
        // Arrange
        final Connection connection = mock(Connection.class);
        final PreparedStatement statement = mock(PreparedStatement.class);
        final ResultSet resultSet = mock(ResultSet.class);
        when(this.dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        // Act
        final IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> this.generator.generate()
        );

        // Assert
        assertEquals("Failed to generate identifier", exception.getMessage());
        assertInstanceOf(SQLException.class, exception.getCause());
        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void generateThrowsIllegalStateWhenDatabaseConnectionFails() throws SQLException {
        // Arrange
        final SQLException sqlException = new SQLException("connection refused");
        when(this.dataSource.getConnection()).thenThrow(sqlException);

        // Act
        final IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> this.generator.generate()
        );

        // Assert
        assertEquals("Failed to generate identifier", exception.getMessage());
        assertEquals(sqlException, exception.getCause());
    }

}
