package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.auth.GeneratedPassword;
import com.zhurakv.gym_crm.models.auth.Token;
import com.zhurakv.gym_crm.models.auth.TokenSubject;
import com.zhurakv.gym_crm.models.auth.TokenType;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.auth.*;
import com.zhurakv.gym_crm.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.CreateTrainerDto;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.services.auth.CredentialsService;
import com.zhurakv.gym_crm.services.auth.SessionService;
import com.zhurakv.gym_crm.services.auth.TokenService;
import com.zhurakv.gym_crm.services.hasher.PasswordHasher;
import com.zhurakv.gym_crm.services.notifier.PasswordNotifier;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultAuthServiceTest {

    private static final Instant NOW = Instant.parse("2025-01-01T10:00:00Z");

    @Mock
    private CredentialsService credentialsService;
    @Mock
    private PasswordNotifier passwordNotifier;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private SessionService sessionService;
    @Mock
    private TokenService tokenService;
    @Mock
    private UserRepositoryReader userRepositoryReader;
    @Mock
    private UserRepositoryWriter userRepositoryWriter;
    @InjectMocks
    private DefaultAuthService service;

    @Test
    void registerTraineeCreatesTraineeNotifiesPasswordStartsSessionAndIssuesTokens() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed-pass", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final Trainee trainee = new Trainee(10L, user);
        final TraineeResult traineeResult = TraineeResult.of(trainee);
        final SessionResult session = sessionResult(50L, user, Set.of(User.Role.TRAINEE));
        when(this.credentialsService.generate()).thenReturn(new GeneratedPassword("raw-pass", "hashed-pass"));
        when(this.traineeService.create(any(CreateTraineeDto.class))).thenReturn(traineeResult);
        
        // Act
        final CredentialsResult result = this.service.register(new RegisterTraineeDto(new RegisterDto("John", "Smith", LocalDate.of(1990, 1, 1), "Address")));

        // Assert
        final ArgumentCaptor<CreateTraineeDto> createCaptor = ArgumentCaptor.forClass(CreateTraineeDto.class);
        verify(this.traineeService).create(createCaptor.capture());
        assertEquals("John", createCaptor.getValue().createUserDto().firstName());
        assertEquals("Smith", createCaptor.getValue().createUserDto().lastName());
        assertEquals("hashed-pass", createCaptor.getValue().createUserDto().password());
        assertEquals(Set.of(User.Role.TRAINEE), createCaptor.getValue().createUserDto().roles());
        verify(this.passwordNotifier).send(traineeResult.userResult(), "raw-pass");
        assertEquals(new CredentialsResult("John.Smith", "raw-pass"), result);
        verifyNoInteractions(this.sessionService, this.tokenService);
    }

    @Test
    void registerTrainerCreatesTrainerNotifiesPasswordStartsSessionAndIssuesTokens() {
        // Arrange
        final User user = new User(2L, "Jane", "Doe", "Jane.Doe", "hashed-pass", Set.of(User.Role.TRAINER), LocalDate.of(1990, 1, 1), "Address");
        final Set<Specialization> specializations = Set.of(Specialization.YOGA);
        final Set<Audience> audiences = Set.of(Audience.WOMEN);
        final Trainer trainer = new Trainer(20L, user, specializations, audiences);
        final TrainerResult trainerResult = TrainerResult.of(trainer);
        final SessionResult session = sessionResult(60L, user, Set.of(User.Role.TRAINER));
        when(this.credentialsService.generate()).thenReturn(new GeneratedPassword("raw-pass", "hashed-pass"));
        when(this.trainerService.create(any(CreateTrainerDto.class))).thenReturn(trainerResult);
        
        // Act
        final CredentialsResult result = this.service.register(
                new RegisterTrainerDto(
                        new RegisterDto("Jane", "Doe", LocalDate.of(1990, 1, 1), "Address"),
                        specializations,
                        audiences
                ));

        // Assert
        final ArgumentCaptor<CreateTrainerDto> createCaptor = ArgumentCaptor.forClass(CreateTrainerDto.class);
        verify(this.trainerService).create(createCaptor.capture());
        assertEquals("Jane", createCaptor.getValue().createUserDto().firstName());
        assertEquals("Doe", createCaptor.getValue().createUserDto().lastName());
        assertEquals("hashed-pass", createCaptor.getValue().createUserDto().password());
        assertEquals(Set.of(User.Role.TRAINER), createCaptor.getValue().createUserDto().roles());
        assertEquals(specializations, createCaptor.getValue().specializations());
        assertEquals(audiences, createCaptor.getValue().audiences());
        verify(this.passwordNotifier).send(trainerResult.userResult(), "raw-pass");
        assertEquals(new CredentialsResult("Jane.Doe", "raw-pass"), result);
        verifyNoInteractions(this.sessionService, this.tokenService);
    }

    @Test
    void loginCreatesSessionWithUserRolesAndIssuesTokensWhenCredentialsValid() {
        // Arrange
        final Set<User.Role> expectedRoles = Set.of(User.Role.TRAINEE);
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed-pass", expectedRoles, LocalDate.of(1990, 1, 1), "Address");
        final SessionResult session = sessionResult(70L, user, expectedRoles);
        when(this.userRepositoryReader.findByUsername("John.Smith")).thenReturn(Optional.of(user));
        when(this.passwordHasher.verify("raw-pass", "hashed-pass")).thenReturn(true);
        when(this.sessionService.create(new CreateSessionDto(1L))).thenReturn(session);
        this.stubTokens("access-token", "refresh-token");

        // Act
        final AuthResult result = this.service.login(new LoginDto("John.Smith", "raw-pass"));

        // Assert
        assertEquals(new AuthResult("access-token", "refresh-token"), result);
        verify(this.sessionService).create(new CreateSessionDto(1L));
        this.verifyTokenSubjects(1L, 70L);
    }

    @Test
    void loginCreatesSessionWithAllUserRolesWhenUserHasMultipleRoles() {
        // Arrange
        final Set<User.Role> expectedRoles = Set.of(User.Role.TRAINEE, User.Role.TRAINER);
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed-pass", expectedRoles, LocalDate.of(1990, 1, 1), "Address");
        final SessionResult session = sessionResult(71L, user, expectedRoles);
        when(this.userRepositoryReader.findByUsername("John.Smith")).thenReturn(Optional.of(user));
        when(this.passwordHasher.verify("raw-pass", "hashed-pass")).thenReturn(true);
        when(this.sessionService.create(new CreateSessionDto(1L))).thenReturn(session);
        this.stubTokens("access-token", "refresh-token");

        // Act
        final AuthResult result = this.service.login(new LoginDto("John.Smith", "raw-pass"));

        // Assert
        assertEquals(new AuthResult("access-token", "refresh-token"), result);
        verify(this.sessionService).create(new CreateSessionDto(1L));
    }

    @Test
    void loginCreatesSessionWithAdminRoleWhenUserIsAdmin() {
        // Arrange
        final Set<User.Role> expectedRoles = Set.of(User.Role.ADMIN);
        final User user = new User(3L, "Ada", "Admin", "Ada.Admin", "hashed-pass", expectedRoles, LocalDate.of(1990, 1, 1), "Address");
        final SessionResult session = sessionResult(72L, user, expectedRoles);
        when(this.userRepositoryReader.findByUsername("Ada.Admin")).thenReturn(Optional.of(user));
        when(this.passwordHasher.verify("raw-pass", "hashed-pass")).thenReturn(true);
        when(this.sessionService.create(new CreateSessionDto(3L))).thenReturn(session);
        this.stubTokens("access-token", "refresh-token");

        // Act
        final AuthResult result = this.service.login(new LoginDto("Ada.Admin", "raw-pass"));

        // Assert
        assertEquals(new AuthResult("access-token", "refresh-token"), result);
        verify(this.sessionService).create(new CreateSessionDto(3L));
        this.verifyTokenSubjects(3L, 72L);
    }

    @Test
    void loginThrowsUnauthorizedWhenUserDoesNotExist() {
        // Arrange
        when(this.userRepositoryReader.findByUsername("unknown")).thenReturn(Optional.empty());

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.login(new LoginDto("unknown", "raw-pass"))
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Invalid credentials", exception.getMessage());
        verifyNoInteractions(this.passwordHasher, this.sessionService, this.tokenService);
    }

    @Test
    void loginThrowsUnauthorizedWhenPasswordDoesNotMatch() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed-pass", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.userRepositoryReader.findByUsername("John.Smith")).thenReturn(Optional.of(user));
        when(this.passwordHasher.verify("wrong-pass", "hashed-pass")).thenReturn(false);

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.login(new LoginDto("John.Smith", "wrong-pass"))
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Invalid credentials", exception.getMessage());
        verifyNoInteractions(this.sessionService, this.tokenService);
    }

    @Test
    void loginThrowsUnauthorizedWhenUserHasNoRoles() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed-pass", Set.of(), LocalDate.of(1990, 1, 1), "Address");
        when(this.userRepositoryReader.findByUsername("John.Smith")).thenReturn(Optional.of(user));
        when(this.passwordHasher.verify("raw-pass", "hashed-pass")).thenReturn(true);

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.login(new LoginDto("John.Smith", "raw-pass"))
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("User has no roles", exception.getMessage());
        verifyNoInteractions(this.sessionService, this.tokenService);
    }

    @Test
    void refreshParsesRefreshTokenLoadsActiveSessionAndIssuesNewTokens() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "hashed-pass", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final Token parsed = new Token(99L, 80L, NOW, NOW.plusSeconds(600));
        final SessionResult session = sessionResult(80L, user, Set.of(User.Role.TRAINEE));
        when(this.tokenService.parse("refresh-jwt", TokenType.REFRESH)).thenReturn(parsed);
        when(this.sessionService.getActive(80L)).thenReturn(session);
        this.stubTokens("new-access", "new-refresh");

        // Act
        final AuthResult result = this.service.refresh("refresh-jwt");

        // Assert
        assertEquals(new AuthResult("new-access", "new-refresh"), result);
        this.verifyTokenSubjects(1L, 80L);
    }

    @Test
    void refreshPropagatesUnauthorizedWithoutQueryingSessionWhenTokenIsInvalid() {
        // Arrange
        when(this.tokenService.parse("bad-refresh", TokenType.REFRESH))
                .thenThrow(new UnauthorizedException("Invalid token"));

        // Act & Assert
        assertThrows(UnauthorizedException.class, () -> this.service.refresh("bad-refresh"));
        verifyNoInteractions(this.sessionService);
    }

    @Test
    void logoutParsesAccessTokenAndRevokesSession() {
        // Arrange
        final Token parsed = new Token(99L, 80L, NOW, NOW.plusSeconds(600));
        when(this.tokenService.parse("access-jwt", TokenType.ACCESS)).thenReturn(parsed);

        // Act
        this.service.logout("access-jwt");

        // Assert
        verify(this.sessionService).revoke(80L);
    }

    @Test
    void changePasswordUpdatesUserPasswordWhenOldPasswordMatches() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "old-hashed-pass", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.userRepositoryReader.findByUsername("John.Smith")).thenReturn(Optional.of(user));
        when(this.passwordHasher.verify("old-pass", "old-hashed-pass")).thenReturn(true);
        when(this.passwordHasher.hash("new-pass")).thenReturn("new-hashed-pass");

        final ChangePasswordDto dto = new ChangePasswordDto("John.Smith", "old-pass", "new-pass");

        // Act
        this.service.changePassword(dto);

        // Assert
        assertEquals("new-hashed-pass", user.password());
        verify(this.passwordHasher).hash("new-pass");
        verify(this.userRepositoryWriter).update(user);
    }

    @Test
    void changePasswordThrowsUnauthorizedWhenOldPasswordDoesNotMatch() {
        // Arrange
        final User user = new User(1L, "John", "Smith", "John.Smith", "old-hashed-pass", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        when(this.userRepositoryReader.findByUsername("John.Smith")).thenReturn(Optional.of(user));
        when(this.passwordHasher.verify("wrong-pass", "old-hashed-pass")).thenReturn(false);

        final ChangePasswordDto dto = new ChangePasswordDto("John.Smith", "wrong-pass", "new-pass");

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.changePassword(dto)
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Invalid credentials", exception.getMessage());
        verifyNoInteractions(this.userRepositoryWriter);
    }

    @Test
    void changePasswordThrowsNotFoundWhenUserDoesNotExist() {
        // Arrange
        when(this.userRepositoryReader.findByUsername("John.Smith")).thenReturn(Optional.empty());

        final ChangePasswordDto dto = new ChangePasswordDto("John.Smith", "old-pass", "new-pass");

        // Act
        assertThrows(
                NotFoundException.class,
                () -> this.service.changePassword(dto)
        );

        // Assert
        verifyNoInteractions(this.passwordHasher, this.userRepositoryWriter);
    }

    private void stubTokens(final String accessToken, final String refreshToken) {
        when(this.tokenService.generate(any(TokenSubject.class), eq(TokenType.ACCESS))).thenReturn(accessToken);
        when(this.tokenService.generate(any(TokenSubject.class), eq(TokenType.REFRESH))).thenReturn(refreshToken);
    }

    private void verifyTokenSubjects(final long expectedUserId, final long expectedSessionId) {
        final ArgumentCaptor<TokenSubject> accessSubject = ArgumentCaptor.forClass(TokenSubject.class);
        final ArgumentCaptor<TokenSubject> refreshSubject = ArgumentCaptor.forClass(TokenSubject.class);
        verify(this.tokenService).generate(accessSubject.capture(), eq(TokenType.ACCESS));
        verify(this.tokenService).generate(refreshSubject.capture(), eq(TokenType.REFRESH));
        assertEquals(expectedUserId, accessSubject.getValue().userId());
        assertEquals(expectedSessionId, accessSubject.getValue().sessionId());
        assertNotNull(accessSubject.getValue().issuedAt());
        assertEquals(expectedUserId, refreshSubject.getValue().userId());
        assertEquals(expectedSessionId, refreshSubject.getValue().sessionId());
        assertNotNull(refreshSubject.getValue().issuedAt());
    }

    private static SessionResult sessionResult(
            final long sessionId,
            final User user,
            final Set<User.Role> roles
    ) {
        return new SessionResult(
                new EntityResult(sessionId, NOW, null, com.zhurakv.gym_crm.models.record.RecordState.ACTIVE),
                UserResult.of(user),
                NOW.plusSeconds(3600),
                null
        );
    }

}
