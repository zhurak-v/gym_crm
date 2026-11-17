package com.zhurakv.gym_crm.core.models.entities.account;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;

public class OAuthAccount extends AbstractEntity<Long> {

    private final Account account;
    private final String issuer;

    public OAuthAccount(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Account account,
            final String issuer
    ) {
        super(id, createdAt, updatedAt);
        this.account = account;
        this.issuer = issuer;
    }

    public OAuthAccount(
            final Long id,
            final Account account,
            final String issuer
    ) {
        super(id);
        this.account = account;
        this.issuer = issuer;
    }

    public Account account() {
        return this.account;
    }

    public String subject() {
        return this.account.providerId();
    }

    public String issuer() {
        return this.issuer;
    }

}