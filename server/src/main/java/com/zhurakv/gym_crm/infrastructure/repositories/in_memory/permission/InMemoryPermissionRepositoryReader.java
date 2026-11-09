package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.permission;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.repositories.permission.PermissionRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public final class InMemoryPermissionRepositoryReader
        extends InMemoryRepositoryReader<Long, Permission>
        implements PermissionRepositoryReader {


    public InMemoryPermissionRepositoryReader() {
        super(Long.class, Permission.class);
    }

    @Override
    public Optional<Permission> findByServiceAndAction(final String service, final String action) {
        return this.storage().values().stream()
                .filter(p -> p.service().equals(service))
                .filter(p -> p.action().equals(action))
                .findFirst();
    }

}
