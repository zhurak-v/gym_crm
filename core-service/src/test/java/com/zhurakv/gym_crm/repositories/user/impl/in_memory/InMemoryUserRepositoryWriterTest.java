package com.zhurakv.gym_crm.repositories.user.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryWriterContract;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.user;

class InMemoryUserRepositoryWriterTest extends InMemoryRepositoryWriterContract<User> {

    private final InMemoryUserRepositoryWriter writer = new InMemoryUserRepositoryWriter();
    private final InMemoryUserRepositoryReader reader = new InMemoryUserRepositoryReader();

    @Override
    protected RepositoryWriter<Long, User> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, User> reader() {
        return this.reader;
    }

    @Override
    protected Class<User> expectedEntityType() {
        return User.class;
    }

    @Override
    protected User newEntity(final long id) {
        return user(id);
    }

}