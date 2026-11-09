package com.zhurakv.gym_crm.core.repositories.role;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Optional;

public interface RoleRepositoryReader extends RepositoryReader<Long, Role> {

    @NotNull
    Optional<Role> findByName(@NotNull final String name);

    @NotNull
    List<Role> findByPermissions(@NotNull final List<Permission> permissions);

}
