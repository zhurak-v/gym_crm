package com.zhurakv.gym_crm.infrastructure.repositories.seeders.user;

import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.role.RoleRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public final class UserMapper implements Mapper<UserSeed, User> {

    private final RoleRepositoryReader roleRepositoryReader;

    @Autowired
    public UserMapper(final RoleRepositoryReader roleRepositoryReader) {
        this.roleRepositoryReader = roleRepositoryReader;
    }

    @Override
    public User map(final UserSeed seed) {
        return new User(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                seed.status(),
                this.fetchRoles(seed.roles())
        );
    }

    private Set<Role> fetchRoles(final Set<String> roleNames) {
        return roleNames.stream()
                .map(name -> this.roleRepositoryReader.findByName(name)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Role not found: " + name
                        )))
                .collect(Collectors.toSet());
    }

}
