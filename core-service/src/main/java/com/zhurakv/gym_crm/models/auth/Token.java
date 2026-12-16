package com.zhurakv.gym_crm.models.auth;

import com.zhurakv.gym_crm.models.expirable.Expirable;
import com.zhurakv.gym_crm.models.identifiable.Identifiable;

import java.time.Instant;

public class Token implements Identifiable<Long>, Expirable {

    private final Long id;
    private final Long sessionId;
    private final Instant issuedAt;
    private final Instant expiresAt;

    public Token(
            final Long id,
            final Long sessionId,
            final Instant issuedAt,
            final Instant expiresAt
    ) {
        this.id = id;
        this.sessionId = sessionId;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
    }

    @Override
    public Long id() {
        return this.id;
    }

    public Long sessionId() {
        return this.sessionId;
    }

    @Override
    public Instant issuedAt() {
        return this.issuedAt;
    }

    @Override
    public Instant expiresAt() {
        return this.expiresAt;
    }

}
