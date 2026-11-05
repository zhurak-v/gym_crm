package com.zhurakv.gym_crm.core.models.entities.user;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.role.Role;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class User extends AbstractEntity<Long> {

    private final Set<Role> roles;

    public User(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Set<Role> roles
    ) {
        super(id, createdAt, updatedAt);
        this.roles = roles;
    }

    public User(
            final Long id,
            final Set<Role> roles
    ) {
        super(id);
        this.roles = roles;
    }

    public Set<Role> roles() {
        return Collections.unmodifiableSet(this.roles);
    }

}
