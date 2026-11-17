package com.zhurakv.gym_crm.core.models.entities.account;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;

import java.time.Instant;

public class EmailAccount extends AbstractEntity<Long> {

    private final Account account;

    public EmailAccount(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Account account
    ) {
        super(id, createdAt, updatedAt);
        this.account = account;
    }

    public EmailAccount(
            final Long id,
            final Account account
    ) {
        super(id);
        this.account = account;
    }

    public Account account() {
        return this.account;
    }

    public String email() {
        return this.account.providerId();
    }

    public String domain() {
        final String email = this.email();
        return email.substring(email.indexOf('@') + 1);
    }

}