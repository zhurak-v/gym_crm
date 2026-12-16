package com.zhurakv.gym_crm.repositories.user.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryWriter;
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