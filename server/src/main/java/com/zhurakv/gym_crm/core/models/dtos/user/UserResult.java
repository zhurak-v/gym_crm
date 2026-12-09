package com.zhurakv.gym_crm.core.models.dtos.user;

import com.zhurakv.gym_crm.core.models.dtos.EntityResult;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

public record UserResult(
        @NotNull EntityResult entityResult,
        @NotNull String firstName,
        @NotNull String lastName,
        @NotNull String username,
        @NotNull User.UserStatus status
) {

    public static UserResult of(@NotNull final User user) {
        return new UserResult(
                EntityResult.of(user),
                user.firstName(),
                user.lastName(),
                user.username(),
                user.status()
        );
    }

}
