package com.zhurakv.gym_crm.infrastructure.configurations.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

public final class LoggingConfiguration {

    private static final String PATTERN = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
    private static final String APPENDER_NAME = "CONSOLE";
    private static final String SPRING_LOGGER_NAME = "org.springframework";

    private final AtomicBoolean configured;
    private final String pattern;
    private final String appenderName;
    private final String springLoggerName;
    private final Level springLevel;
    private final Level rootLevel;

    private static final class LoggingConfigurationHolder {
        private static final LoggingConfiguration INSTANCE = new LoggingConfiguration();
    }

    private LoggingConfiguration() {
        this.configured = new AtomicBoolean(false);
        this.pattern = PATTERN;
        this.appenderName = APPENDER_NAME;
        this.springLoggerName = SPRING_LOGGER_NAME;
        this.springLevel = Level.INFO;
        this.rootLevel = Level.INFO;
    }

    public static void configure() {
        final LoggingConfiguration configuration = LoggingConfigurationHolder.INSTANCE;

        if (!configuration.configured.compareAndSet(false, true)) {
            return;
        }

        configuration.apply();
    }

    private void apply() {
        final LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        loggerContext.reset();

        final PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(loggerContext);
        encoder.setPattern(pattern);
        encoder.start();

        final ConsoleAppender<ILoggingEvent> consoleAppender = new ConsoleAppender<>();
        consoleAppender.setContext(loggerContext);
        consoleAppender.setName(appenderName);
        consoleAppender.setEncoder(encoder);
        consoleAppender.start();

        loggerContext.getLogger(springLoggerName).setLevel(springLevel);

        final Logger rootLogger = loggerContext.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(rootLevel);
        rootLogger.addAppender(consoleAppender);
    }
}