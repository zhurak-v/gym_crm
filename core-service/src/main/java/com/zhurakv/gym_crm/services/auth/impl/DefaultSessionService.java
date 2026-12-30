package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.dtos.auth.CreateSessionDto;
import com.zhurakv.gym_crm.models.dtos.auth.SessionResult;
import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryReader;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryWriter;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.services.auth.SessionService;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class DefaultSessionService implements SessionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultSessionService.class);

    private final IdentifierGenerator<Long> identifierGenerator;
    private final UserRepositoryReader userRepositoryReader;
    private final SessionRepositoryReader sessionRepositoryReader;
    private final SessionRepositoryWriter sessionRepositoryWriter;
    private final Duration sessionLifetime;

    @Autowired
    public DefaultSessionService(
            final IdentifierGenerator<Long> identifierGenerator,
            final UserRepositoryReader userRepositoryReader,
            final SessionRepositoryReader sessionRepositoryReader,
            final SessionRepositoryWriter sessionRepositoryWriter,
            @Value("${app.auth.session.expiration}") final String sessionLifetime
    ) {
        this.identifierGenerator = identifierGenerator;
        this.userRepositoryReader = userRepositoryReader;
        this.sessionRepositoryReader = sessionRepositoryReader;
        this.sessionRepositoryWriter = sessionRepositoryWriter;
        this.sessionLifetime = Duration.parse(sessionLifetime);
    }

    @Override
    @Transactional
    public SessionResult create(final CreateSessionDto dto) {
        final User user = this.userRepositoryReader.find(dto.userId())
                .orElseThrow(() -> new UnauthorizedException("User not found for session creation"));
        final Session session = new Session(
                this.identifierGenerator.generate(),
                user,
                Instant.now().plus(this.sessionLifetime)
        );
        return SessionResult.of(this.sessionRepositoryWriter.save(session));
    }

    @Override
    @Transactional(readOnly = true)
    public SessionResult getActive(final Long sessionId) {
        final Session session = this.sessionRepositoryReader.find(sessionId)
                .orElseThrow(() -> new UnauthorizedException("Session not found: " + sessionId));
        if (session.revoked() || !session.expiresAt().isAfter(Instant.now())) {
            throw new UnauthorizedException("Session is not active: " + sessionId);
        }
        return SessionResult.of(session);
    }

    @Override
    @Transactional
    public void revoke(final Long sessionId) {
        final Session session = this.sessionRepositoryReader.find(sessionId)
                .orElseThrow(() -> new UnauthorizedException("Session not found: " + sessionId));
        if (!session.revoked()) {
            session.revoke();
            this.sessionRepositoryWriter.update(session);
        }
    }

    @Override
    @Transactional
    public int deleteExpired() {
        final List<Session> expired = this.sessionRepositoryReader.findExpired(Instant.now());
        expired.forEach(session -> this.sessionRepositoryWriter.delete(session.id()));
        return expired.size();
    }

    @Transactional
    @Scheduled(fixedDelayString = "${app.auth.session.cleanup-interval:PT1M}")
    void cleanup() {
        try {
            final int removed = this.deleteExpired();
            if (removed > 0) {
                LOGGER.info("Removed {} expired sessions", removed);
            }
        } catch (final RuntimeException exception) {
            LOGGER.error("Session cleanup failed", exception);
        }
    }

}
