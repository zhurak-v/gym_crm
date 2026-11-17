package com.zhurakv.gym_crm.infrastructure.repositories.seeders.role;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import com.zhurakv.gym_crm.core.repositories.permission.PermissionRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.role.RoleRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.role.RoleRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Order(2)
@Component
public final class RoleSeeder implements Seeder {

    private static final String ADMIN_ROLE_NAME = "admin";

    private final PermissionRepositoryReader permissionRepositoryReader;
    private final RoleRepositoryReader repositoryReader;
    private final RoleRepositoryWriter repositoryWriter;

    @Autowired
    public RoleSeeder(
            final PermissionRepositoryReader permissionRepositoryReader,
            final RoleRepositoryReader repositoryReader,
            final RoleRepositoryWriter repositoryWriter
    ) {
        this.permissionRepositoryReader = permissionRepositoryReader;
        this.repositoryReader = repositoryReader;
        this.repositoryWriter = repositoryWriter;
    }

    @Override
    public void seed() {
        this.setupAdminRole();
    }

    private void setupAdminRole() {
        this.setupRole(ADMIN_ROLE_NAME, this.fetchAllPermissions());
    }

    private void setupRole(final String roleName, final Set<Permission> permissions) {
        final Role role = this.findOrCreateRole(roleName);

        if (!role.permissions().equals(permissions)) {
            role.setPermissions(permissions);
            this.repositoryWriter.update(role);
        }
    }

    private Role findOrCreateRole(final String roleName) {
        return this.repositoryReader.findByName(roleName)
                .orElseGet(() -> this.repositoryWriter.save(new Role(
                        this.generateRoleId(),
                        roleName,
                        Set.of())
                ));
    }

    private long generateRoleId() {
        return UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE;
    }

    private Set<Permission> fetchAllPermissions() {
        return Set.copyOf(this.permissionRepositoryReader.findAll(Pagination.all()));
    }
}