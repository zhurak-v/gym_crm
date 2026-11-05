package com.zhurakv.gym_crm.core.models.entities.account;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;

public class Account extends AbstractEntity<Long> {

    public enum AccountStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED
    }

    private final String providerId;
    private AccountStatus status;
    private boolean verified;
    private final User user;

    protected Account(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String providerId,
            final AccountStatus status,
            final boolean verified,
            final User user
    ) {
        super(id, createdAt, updatedAt);
        this.providerId = providerId;
        this.status = status;
        this.verified = verified;
        this.user = user;
    }

    protected Account(
            final Long id,
            final String providerId,
            final AccountStatus status,
            final boolean verified,
            final User user
    ) {
        super(id);
        this.providerId = providerId;
        this.status = status;
        this.verified = verified;
        this.user = user;
    }

    public String providerId() {
        return this.providerId;
    }

    public AccountStatus status() {
        return this.status;
    }

    public AccountStatus setStatus(final AccountStatus status) {
        this.status = status;
        return this.status;
    }

    public boolean verified() {
        return this.verified;
    }

    public boolean setVerified(final boolean verified) {
        this.verified = verified;
        return this.verified;
    }

    public User user() {
        return this.user;
    }

}
