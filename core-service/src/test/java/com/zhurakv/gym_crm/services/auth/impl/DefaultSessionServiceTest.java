package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.dtos.auth.CreateSessionDto;
import com.zhurakv.gym_crm.models.dtos.auth.SessionResult;
import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryReader;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryWriter;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultSessionServiceTest {

    private static final Duration SESSION_LIFETIME = Duration.ofHours(1);

    @Mock
    private IdentifierGenerator<Long> identifierGenerator;
    @Mock
    private UserRepositoryReader userRepositoryReader;
    @Mock
    private SessionRepositoryReader sessionRepositoryReader;
    @Mock
    private SessionRepositoryWriter sessionRepositoryWriter;

    private DefaultSessionService service;

    @BeforeEach
    void setUp() {
        this.service = new DefaultSessionService(
                this.identifierGenerator,
                this.userRepositoryReader,
                this.sessionRepositoryReader,
                this.sessionRepositoryWriter,
                "PT1H"
        );
    }

    @Test
    void createSavesSessionWithGeneratedIdRolesAndConfiguredExpirationWhenUserExists() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final Set<User.Role> roles = Set.of(User.Role.TRAINEE);
        when(this.userRepositoryReader.find(1L)).thenReturn(Optional.of(user));
        when(this.identifierGenerator.generate()).thenReturn(20L);
        when(this.sessionRepositoryWriter.save(any(Session.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        final Instant before = Instant.now();

        // Act
        final SessionResult result = this.service.create(new CreateSessionDto(1L));
        final Instant after = Instant.now();

        // Assert
        final ArgumentCaptor<Session> saved = ArgumentCaptor.forClass(Session.class);
        verify(this.sessionRepositoryWriter).save(saved.capture());
        assertEquals(20L, saved.getValue().id());
        assertSame(user, saved.getValue().user());
        assertFalse(saved.getValue().revoked());
        assertFalse(saved.getValue().expiresAt().isBefore(before.plus(SESSION_LIFETIME)));
        assertFalse(saved.getValue().expiresAt().isAfter(after.plus(SESSION_LIFETIME)));
        assertEquals(SessionResult.of(saved.getValue()), result);
    }

    @Test
    void createThrowsUnauthorizedWhenUserDoesNotExist() {
        // Arrange
        when(this.userRepositoryReader.find(1L)).thenReturn(Optional.empty());

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.create(new CreateSessionDto(1L))
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("User not found for session creation", exception.getMessage());
        verifyNoInteractions(this.identifierGenerator, this.sessionRepositoryWriter);
    }

    @Test
    void getActiveReturnsSessionResultWhenSessionIsNotRevokedAndNotExpired() {
        // Arrange
        final Session session = activeSession(5L, Instant.now().plusSeconds(300));
        when(this.sessionRepositoryReader.find(5L)).thenReturn(Optional.of(session));

        // Act
        final SessionResult result = this.service.getActive(5L);

        // Assert
        assertEquals(SessionResult.of(session), result);
    }

    @Test
    void getActiveThrowsUnauthorizedWhenSessionDoesNotExist() {
        // Arrange
        when(this.sessionRepositoryReader.find(5L)).thenReturn(Optional.empty());

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.getActive(5L)
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Session not found: 5", exception.getMessage());
    }

    @Test
    void getActiveThrowsUnauthorizedWhenSessionIsRevoked() {
        // Arrange
        final Session session = activeSession(5L, Instant.now().plusSeconds(300));
        session.revoke();
        when(this.sessionRepositoryReader.find(5L)).thenReturn(Optional.of(session));

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.getActive(5L)
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Session is not active: 5", exception.getMessage());
    }

    @Test
    void getActiveThrowsUnauthorizedWhenSessionIsExpired() {
        // Arrange
        final Session session = activeSession(5L, Instant.now().minusSeconds(1));
        when(this.sessionRepositoryReader.find(5L)).thenReturn(Optional.of(session));

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.getActive(5L)
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Session is not active: 5", exception.getMessage());
    }

    @Test
    void revokeMarksSessionRevokedAndUpdatesItWhenActive() {
        // Arrange
        final Session session = activeSession(5L, Instant.now().plusSeconds(300));
        when(this.sessionRepositoryReader.find(5L)).thenReturn(Optional.of(session));

        // Act
        this.service.revoke(5L);

        // Assert
        assertTrue(session.revoked());
        verify(this.sessionRepositoryWriter).update(session);
    }

    @Test
    void revokeSkipsUpdateWhenSessionIsAlreadyRevoked() {
        // Arrange
        final Session session = activeSession(5L, Instant.now().plusSeconds(300));
        final Instant revokedAt = session.revoke();
        when(this.sessionRepositoryReader.find(5L)).thenReturn(Optional.of(session));

        // Act
        this.service.revoke(5L);

        // Assert
        assertEquals(revokedAt, session.revokedAt().orElseThrow());
        verifyNoInteractions(this.sessionRepositoryWriter);
    }

    @Test
    void revokeThrowsUnauthorizedWhenSessionDoesNotExist() {
        // Arrange
        when(this.sessionRepositoryReader.find(5L)).thenReturn(Optional.empty());

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.revoke(5L)
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Session not found: 5", exception.getMessage());
        verifyNoInteractions(this.sessionRepositoryWriter);
    }

    @Test
    void deleteExpiredDeletesEveryExpiredSessionAndReturnsCount() {
        // Arrange
        final Session first = activeSession(1L, Instant.now().minusSeconds(10));
        final Session second = activeSession(2L, Instant.now().minusSeconds(20));
        when(this.sessionRepositoryReader.findExpired(any(Instant.class))).thenReturn(java.util.List.of(first, second));

        // Act
        final int removed = this.service.deleteExpired();

        // Assert
        assertEquals(2, removed);
        verify(this.sessionRepositoryWriter).delete(1L);
        verify(this.sessionRepositoryWriter).delete(2L);
    }

    private static Session activeSession(final long id, final Instant expiresAt) {
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        return new Session(id, user, expiresAt);
    }

}
