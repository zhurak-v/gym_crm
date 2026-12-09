package com.zhurakv.gym_crm.core.models.entities.user;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.record.RecordState;

import java.time.Instant;

public class User extends AbstractEntity<Long> {

    public enum UserStatus {
        ACTIVE,
        SUSPENDED,
        BANNED
    }

    private String firstName;
    private String lastName;
    private final String username;
    private final String password;
    private UserStatus status;

    public User(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final RecordState state,
            final String firstName,
            final String lastName,
            final String username,
            final String password,
            final UserStatus status
    ) {
        super(id, createdAt, updatedAt, state);
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.status = status;
    }

    public User(
            final Long id,
            final String firstName,
            final String lastName,
            final String username,
            final String password
    ) {
        super(id);
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.status = UserStatus.ACTIVE;
    }

    public String firstName() {
        return this.firstName;
    }

    public String setFirstName(final String firstName) {
        this.firstName = firstName;
        return this.firstName;
    }

    public String lastName() {
        return this.lastName;
    }

    public String setLastName(final String lastName) {
        this.lastName = lastName;
        return this.lastName;
    }

    public String username() {
        return this.username;
    }

    public String password() {
        return this.password;
    }

    public UserStatus status() {
        return this.status;
    }

    public boolean active() {
        return this.status == UserStatus.ACTIVE;
    }

    public UserStatus setStatus(final UserStatus status) {
        this.status = status;
        return this.status;
    }

}
