package com.zhurakv.gym_crm.controllers.user.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;

import java.time.LocalDate;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserProfileResponse(
        @JsonProperty("id") Long id,
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("dateOfBirth") LocalDate dateOfBirth,
        @JsonProperty("address") String address,
        @JsonProperty("status") User.UserStatus status,
        @JsonProperty("roles") Set<User.Role> roles
) {

    public static UserProfileResponse of(final UserResult user) {
        return new UserProfileResponse(
                user.entityResult().id(),
                user.username(),
                user.firstName(),
                user.lastName(),
                user.dateOfBirth(),
                user.address(),
                user.status(),
                user.roles()
        );
    }

}
