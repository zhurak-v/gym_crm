package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.auth.GeneratedPassword;
import com.zhurakv.gym_crm.models.auth.Token;
import com.zhurakv.gym_crm.models.auth.TokenSubject;
import com.zhurakv.gym_crm.models.auth.TokenType;
import com.zhurakv.gym_crm.models.dtos.auth.*;
import com.zhurakv.gym_crm.models.dtos.trainee.CreateTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.CreateTrainerDto;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.services.auth.AuthService;
import com.zhurakv.gym_crm.services.auth.CredentialsService;
import com.zhurakv.gym_crm.services.auth.SessionService;
import com.zhurakv.gym_crm.services.auth.TokenService;
import com.zhurakv.gym_crm.services.hasher.PasswordHasher;
import com.zhurakv.gym_crm.services.notifier.PasswordNotifier;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;

@Service
public class DefaultAuthService implements AuthService {

    private final CredentialsService credentialsService;
    private final PasswordNotifier passwordNotifier;
    private final PasswordHasher passwordHasher;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final SessionService sessionService;
    private final TokenService tokenService;
    private final UserRepositoryReader userRepositoryReader;
    private final UserRepositoryWriter userRepositoryWriter;

    @Autowired
    public DefaultAuthService(
            final CredentialsService credentialsService,
            final PasswordNotifier passwordNotifier,
            final PasswordHasher passwordHasher,
            final TraineeService traineeService,
            final TrainerService trainerService,
            final SessionService sessionService,
            final TokenService tokenService,
            final UserRepositoryReader userRepositoryReader,
            final UserRepositoryWriter userRepositoryWriter
    ) {
        this.credentialsService = credentialsService;
        this.passwordNotifier = passwordNotifier;
        this.passwordHasher = passwordHasher;
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.sessionService = sessionService;
        this.tokenService = tokenService;
        this.userRepositoryReader = userRepositoryReader;
        this.userRepositoryWriter = userRepositoryWriter;
    }

    @Override
    @Transactional
    public CredentialsResult register(final RegisterTraineeDto dto) {
        final GeneratedPassword password = this.credentialsService.generate();
        final TraineeResult trainee = this.traineeService.create(
                new CreateTraineeDto(this.userDto(dto.register(), password, User.Role.TRAINEE))
        );
        return this.notifyCredentials(trainee.userResult(), password);
    }

    @Override
    @Transactional
    public CredentialsResult register(final RegisterTrainerDto dto) {
        final GeneratedPassword password = this.credentialsService.generate();
        final TrainerResult trainer = this.trainerService.create(new CreateTrainerDto(
                this.userDto(dto.register(), password, User.Role.TRAINER),
                dto.specializations(),
                dto.audiences()
        ));
        return this.notifyCredentials(trainer.userResult(), password);
    }

    private CreateUserDto userDto(
            final RegisterDto dto,
            final GeneratedPassword password,
            final User.Role role
    ) {
        return new CreateUserDto(
                dto.firstName(),
                dto.lastName(),
                password.hashed(),
                Set.of(role),
                dto.dateOfBirth(),
                dto.address()
        );
    }

    private CredentialsResult notifyCredentials(
            final UserResult user,
            final GeneratedPassword password
    ) {
        this.passwordNotifier.send(user, password.raw());
        return new CredentialsResult(user.username(), password.raw());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResult authenticate(final LoginDto dto) {
        final User user = this.userRepositoryReader.findByUsername(dto.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (!this.passwordHasher.verify(dto.password(), user.password())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        return UserResult.of(user);
    }

    @Override
    @Transactional
    public AuthResult login(final LoginDto dto) {
        final User user = this.userRepositoryReader.findByUsername(dto.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (!this.passwordHasher.verify(dto.password(), user.password())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        final Set<User.Role> roles = user.roles();
        if (roles.isEmpty()) {
            throw new UnauthorizedException("User has no roles");
        }
        final SessionResult session = this.sessionService.create(new CreateSessionDto(user.id()));
        return this.issueTokens(session);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResult refresh(final String refreshToken) {
        final Token token = this.tokenService.parse(refreshToken, TokenType.REFRESH);
        final SessionResult session = this.sessionService.getActive(token.sessionId());
        return this.issueTokens(session);
    }

    @Override
    @Transactional
    public void logout(final String accessToken) {
        final Token token = this.tokenService.parse(accessToken, TokenType.ACCESS);
        this.sessionService.revoke(token.sessionId());
    }

    @Override
    @Transactional
    public void changePassword(final ChangePasswordDto dto) {
        final User user = this.userRepositoryReader.findByUsername(dto.username())
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!this.passwordHasher.verify(dto.oldPassword(), user.password())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        final String hashedNewPassword = this.passwordHasher.hash(dto.newPassword());
        user.setPassword(hashedNewPassword);

        this.userRepositoryWriter.update(user);
    }

    private AuthResult issueTokens(final SessionResult session) {
        final TokenSubject subject = new TokenSubject(
                session.userResult().entityResult().id(),
                session.entityResult().id(),
                Instant.now()
        );
        return new AuthResult(
                this.tokenService.generate(subject, TokenType.ACCESS),
                this.tokenService.generate(subject, TokenType.REFRESH)
        );
    }

}