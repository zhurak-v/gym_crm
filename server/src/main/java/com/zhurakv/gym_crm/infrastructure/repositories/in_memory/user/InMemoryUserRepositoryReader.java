package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

@Service
public class InMemoryUserRepositoryReader
        extends InMemoryRepositoryReader<Long, User>
        implements UserRepositoryReader {

    public InMemoryUserRepositoryReader() {
        super(Long.class, User.class);
    }

}