package com.zhurakv.gym_crm.models.dtos.user;

import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.util.EnumSet;
import java.util.Set;

public record CreateUserDto(
    @NotNull String firstName,
    @NotNull String lastName,
    @NotNull String password,
    @NotNull Set<User.Role> roles
) {

    public CreateUserDto withRole(final User.Role role) {
        if (this.roles != null && this.roles.contains(role)) {
            return this;
        }
        final Set<User.Role> updated = (this.roles == null || this.roles.isEmpty())
                ? EnumSet.of(role)
                : EnumSet.copyOf(this.roles);
        updated.add(role);
        return new CreateUserDto(this.firstName, this.lastName, this.password, Set.copyOf(updated));
    }

}