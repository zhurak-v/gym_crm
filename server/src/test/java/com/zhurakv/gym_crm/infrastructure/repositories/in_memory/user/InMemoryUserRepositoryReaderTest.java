package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.user;

class InMemoryUserRepositoryReaderTest extends InMemoryRepositoryReaderContract<User> {

    private final InMemoryUserRepositoryReader<User> reader = new InMemoryUserRepositoryReader<>(User.class);
    private final InMemoryUserRepositoryWriter<User> writer = new InMemoryUserRepositoryWriter<>(User.class);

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

    @Override
    protected void persist(final User entity) {
        this.writer.save(entity);
    }

}
