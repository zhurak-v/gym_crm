package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;

public class InMemoryUserRepositoryWriter<U extends User>
        extends InMemoryRepositoryWriter<Long, U>
        implements UserRepositoryWriter<U> {

    public InMemoryUserRepositoryWriter(final Class<U> entityClass) {
        super(Long.class, entityClass);
    }

}
