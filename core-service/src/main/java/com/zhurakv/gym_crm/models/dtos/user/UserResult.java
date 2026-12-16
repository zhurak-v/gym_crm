package com.zhurakv.gym_crm.models.dtos.user;

import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UserResult(
        @NotNull EntityResult entityResult,
        @NotNull String firstName,
        @NotNull String lastName,
        @NotNull String username,
        @NotNull User.UserStatus status,
        @NotNull Set<User.Role> roles
) {

    public static UserResult of(@NotNull final User user) {
        return new UserResult(
                EntityResult.of(user),
                user.firstName(),
                user.lastName(),
                user.username(),
                user.status(),
                user.roles()
        );
    }

}
