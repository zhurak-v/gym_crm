package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.services.auth.SessionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionCleanupWorkerTest {

    @Mock
    private SessionService sessionService;

    @Test
    void cleanupDeletesExpiredSessions() {
        // Arrange
        final SessionCleanupWorker worker = new SessionCleanupWorker(this.sessionService, "PT1M");

        // Act
        worker.cleanup();

        // Assert
        verify(this.sessionService).deleteExpired();
    }

    @Test
    void cleanupSwallowsFailuresSoTheScheduleKeepsRunning() {
        // Arrange
        final SessionCleanupWorker worker = new SessionCleanupWorker(this.sessionService, "PT1M");
        when(this.sessionService.deleteExpired()).thenThrow(new IllegalStateException("db down"));

        // Act
        worker.cleanup();

        // Assert
        verify(this.sessionService).deleteExpired();
    }

}
