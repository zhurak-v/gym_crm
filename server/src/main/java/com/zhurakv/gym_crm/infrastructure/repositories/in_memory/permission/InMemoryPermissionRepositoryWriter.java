package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.permission;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.repositories.permission.PermissionRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryPermissionRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Permission>
        implements PermissionRepositoryWriter {


    public InMemoryPermissionRepositoryWriter() {
        super(Long.class, Permission.class);
    }



}
