package com.zhurakv.gym_crm.models.dtos.auth;

import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Set;

public record SessionResult(
        @NotNull EntityResult entityResult,
        @NotNull UserResult userResult,
        @NotNull Instant expiresAt,
        Instant revokedAt
) {

    public static SessionResult of(final Session session) {
        return new SessionResult(
                EntityResult.of(session),
                UserResult.of(session.user()),
                session.expiresAt(),
                session.revokedAt().orElse(null)
        );
    }
}
