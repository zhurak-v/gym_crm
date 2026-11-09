package com.zhurakv.gym_crm.core.repositories.permission;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface PermissionRepositoryReader extends RepositoryReader<Long, Permission> {

    @NotNull
    Optional<Permission> findByServiceAndAction(
            @NotNull final String service,
            @NotNull final String action
    );

}
