package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryUserRepositoryWriter
        extends InMemoryRepositoryWriter<Long, User>
        implements UserRepositoryWriter {

    public InMemoryUserRepositoryWriter() {
        super(Long.class, User.class);
    }

    @Override
    public User delete(final Long id) {
        return this.archive(id);
    }

}