package com.zhurakv.gym_crm.core.models.entities.account;

import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;

public class EmailAccount extends Account {

    public EmailAccount(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String providerId,
            final AccountStatus status,
            final boolean verified,
            final User user
    ) {
        super(id, createdAt, updatedAt, providerId, status, verified, user);
    }

    public EmailAccount(
            final Long id,
            final String providerId,
            final AccountStatus status,
            final boolean verified,
            final User user
    ) {
        super(id, providerId, status, verified, user);
    }

    public String email() {
        return this.providerId();
    }

}
