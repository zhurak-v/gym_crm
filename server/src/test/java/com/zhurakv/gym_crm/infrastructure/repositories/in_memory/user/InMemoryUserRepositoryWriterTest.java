package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.user;

class InMemoryUserRepositoryWriterTest extends InMemoryRepositoryWriterContract<User> {

    private final InMemoryUserRepositoryWriter<User> writer = new InMemoryUserRepositoryWriter<>(User.class);
    private final InMemoryUserRepositoryReader<User> reader = new InMemoryUserRepositoryReader<>(User.class);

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
