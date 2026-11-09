package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.role;

import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.role;

class InMemoryRoleRepositoryWriterTest extends InMemoryRepositoryWriterContract<Role> {

    private final InMemoryRoleRepositoryWriter writer = new InMemoryRoleRepositoryWriter();
    private final InMemoryRoleRepositoryReader reader = new InMemoryRoleRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Role> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Role> reader() {
        return this.reader;
    }

    @Override
    protected Class<Role> expectedEntityType() {
        return Role.class;
    }

    @Override
    protected Role newEntity(final long id) {
        return role(id);
    }

}
