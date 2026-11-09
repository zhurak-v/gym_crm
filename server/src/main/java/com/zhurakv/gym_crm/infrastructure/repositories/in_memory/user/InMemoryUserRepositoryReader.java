package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;

public class InMemoryUserRepositoryReader<U extends User>
        extends InMemoryRepositoryReader<Long, U>
        implements UserRepositoryReader<U> {

    public InMemoryUserRepositoryReader(final Class<U> entityClass) {
        super(Long.class, entityClass);
    }

}
