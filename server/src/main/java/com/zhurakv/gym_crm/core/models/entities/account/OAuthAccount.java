package com.zhurakv.gym_crm.core.models.entities.account;

import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;

public class OAuthAccount extends Account {

    private final String issuer;

    public OAuthAccount(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String providerId,
            final Account.AccountStatus status,
            final boolean verified,
            final User user,
            final String issuer
    ) {
        super(id, createdAt, updatedAt, providerId, status, verified, user);
        this.issuer = issuer;
    }

    public OAuthAccount(
            final Long id,
            final String providerId,
            final Account.AccountStatus status,
            final boolean verified,
            final User user,
            final String issuer
    ) {
        super(id, providerId, status, verified, user);
        this.issuer = issuer;
    }

    public String subject() {
        return this.providerId();
    }

    public String issuer() {
        return this.issuer;
    }
}
