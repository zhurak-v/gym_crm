package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.role;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.repositories.role.RoleRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public final class InMemoryRoleRepositoryReader
        extends InMemoryRepositoryReader<Long, Role>
        implements RoleRepositoryReader {

    public InMemoryRoleRepositoryReader() {
        super(Long.class, Role.class);
    }

    @Override
    public Optional<Role> findByName(final String name) {
        return this.storage().values().stream()
                .filter(r -> r.name().equals(name))
                .findFirst();
    }

    @Override
    public List<Role> findByPermissions(final List<Permission> permissions) {
        return this.storage().values().stream()
                .filter(r -> r.permissions().containsAll(permissions))
                .toList();
    }

}
