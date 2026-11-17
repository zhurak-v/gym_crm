package com.zhurakv.gym_crm.core.models.entities.account;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;

import java.time.Instant;

public class PasswordAccount extends AbstractEntity<Long> {

    private final Account account;
    private String password;

    public PasswordAccount(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Account account,
            final String password
    ) {
        super(id, createdAt, updatedAt);
        this.account = account;
        this.password = password;
    }

    public PasswordAccount(
            final Long id,
            final Account account,
            final String password
    ) {
        super(id);
        this.account = account;
        this.password = password;
    }

    public Account account() {
        return this.account;
    }

    public String login() {
        return this.account.providerId();
    }

    public String password() {
        return this.password;
    }

    public String setPassword(final String password) {
        this.password = password;
        return this.password;
    }

}