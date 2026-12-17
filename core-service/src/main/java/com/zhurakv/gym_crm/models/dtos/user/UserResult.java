package com.zhurakv.gym_crm.models.dtos.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

public record UserResult(
        @JsonProperty("entityResult")
        @NotNull EntityResult entityResult,
        @JsonProperty("firstName")
        @NotNull String firstName,
        @JsonProperty("lastName")
        @NotNull String lastName,
        @JsonProperty("username")
        @NotNull String username,
        @JsonProperty("status")
        @NotNull User.UserStatus status,
        @JsonProperty("roles")
        @NotNull Set<User.Role> roles,
        @JsonProperty("dateOfBirth")
        LocalDate dateOfBirth,
        @JsonProperty("address")
        String address
) {

    public static UserResult of(@NotNull final User user) {
        return new UserResult(
                EntityResult.of(user),
                user.firstName(),
                user.lastName(),
                user.username(),
                user.status(),
                user.roles(),
                user.dateOfBirth().orElse(null),
                user.address().orElse(null)
        );
    }

}
