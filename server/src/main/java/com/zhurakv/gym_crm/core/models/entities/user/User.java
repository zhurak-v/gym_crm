package com.zhurakv.gym_crm.core.models.entities.user;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.role.Role;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class User extends AbstractEntity<Long> {

    public enum UserStatus {
        ACTIVE,
        SUSPENDED,
        BANNED
    }

    private UserStatus status;
    private Set<Role> roles;

    public User(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final UserStatus status,
            final Set<Role> roles
    ) {
        super(id, createdAt, updatedAt);
        this.status = status;
        this.roles = roles;
    }

    public User(
            final Long id,
            final UserStatus status,
            final Set<Role> roles
    ) {
        super(id);
        this.status = status;
        this.roles = roles;
    }

    public UserStatus status() {
        return this.status;
    }

    public UserStatus setStatus(final UserStatus status) {
        this.status = status;
        return this.status;
    }

    public Set<Role> roles() {
        return Collections.unmodifiableSet(this.roles);
    }

    public Set<Role> setRoles(final Set<Role> roles) {
        this.roles = roles;
        return Collections.unmodifiableSet(this.roles);
    }

}
