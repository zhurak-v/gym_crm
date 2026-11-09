package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.permission;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.permission;

class InMemoryPermissionRepositoryWriterTest extends InMemoryRepositoryWriterContract<Permission> {

    private final InMemoryPermissionRepositoryWriter writer = new InMemoryPermissionRepositoryWriter();
    private final InMemoryPermissionRepositoryReader reader = new InMemoryPermissionRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Permission> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Permission> reader() {
        return this.reader;
    }

    @Override
    protected Class<Permission> expectedEntityType() {
        return Permission.class;
    }

    @Override
    protected Permission newEntity(final long id) {
        return permission(id);
    }

}
