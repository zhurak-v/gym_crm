package com.zhurakv.gym_crm.models.dtos.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

public record CreateUserDto(
    @JsonProperty("firstName")
    @NotNull String firstName,
    @JsonProperty("lastName")
    @NotNull String lastName,
    @JsonProperty("password")
    @NotNull String password,
    @JsonProperty("roles")
    @NotNull Set<User.Role> roles,
    @JsonProperty("dateOfBirth")
    LocalDate dateOfBirth,
    @JsonProperty("address")
    String address
) {

    public CreateUserDto withRole(final User.Role role) {
        if (this.roles != null && this.roles.contains(role)) {
            return this;
        }
        final Set<User.Role> updated = (this.roles == null || this.roles.isEmpty())
                ? EnumSet.of(role)
                : EnumSet.copyOf(this.roles);
        updated.add(role);
        return new CreateUserDto(this.firstName, this.lastName, this.password,
                Set.copyOf(updated),
                this.dateOfBirth,
                this.address
        );
    }

}