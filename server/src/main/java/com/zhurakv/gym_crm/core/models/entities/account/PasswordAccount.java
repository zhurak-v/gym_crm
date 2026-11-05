package com.zhurakv.gym_crm.core.models.entities.account;

import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;

public class PasswordAccount extends Account {

    private String password;

    public PasswordAccount(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String providerId,
            final AccountStatus status,
            final boolean verified,
            final User user,
            final String password
    ) {
        super(id, createdAt, updatedAt, providerId, status, verified, user);
        this.password = password;
    }

    public PasswordAccount(
            final Long id,
            final String providerId,
            final AccountStatus status,
            final boolean verified,
            final User user,
            final String password
    ) {
        super(id, providerId, status, verified, user);
        this.password = password;
    }

    public String login() {
        return this.providerId();
    }

    public String password() {
        return this.password;
    }

    public String setPassword(final String password) {
        this.password = password;
        return this.password;
    }

}
