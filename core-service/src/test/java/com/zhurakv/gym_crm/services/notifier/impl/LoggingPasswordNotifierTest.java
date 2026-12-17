package com.zhurakv.gym_crm.services.notifier.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingPasswordNotifierTest {

    private final LoggingPasswordNotifier notifier = new LoggingPasswordNotifier();
    private Logger logger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        this.logger = (Logger) LoggerFactory.getLogger(LoggingPasswordNotifier.class);
        this.appender = new ListAppender<>();
        this.appender.start();
        this.logger.addAppender(this.appender);
    }

    @AfterEach
    void tearDown() {
        this.logger.detachAppender(this.appender);
    }

    @Test
    void sendLogsUsernameWithoutExposingRawPassword() {
        // Arrange
        final UserResult user = UserResult.of(
                new User(1L, "John", "Smith", "John.Smith", "hashed", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));
        final String rawPassword = "SecretPassword123!";

        // Act
        this.notifier.send(user, rawPassword);

        // Assert
        assertEquals(1, this.appender.list.size());
        final ILoggingEvent event = this.appender.list.getFirst();
        assertEquals(Level.INFO, event.getLevel());
        assertTrue(event.getFormattedMessage().contains("John.Smith"));
        assertFalse(event.getFormattedMessage().contains(rawPassword));
    }

}
