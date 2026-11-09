package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.role;

import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.repositories.role.RoleRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryRoleRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Role>
        implements RoleRepositoryWriter {

    public InMemoryRoleRepositoryWriter() {
        super(Long.class, Role.class);
    }

}
