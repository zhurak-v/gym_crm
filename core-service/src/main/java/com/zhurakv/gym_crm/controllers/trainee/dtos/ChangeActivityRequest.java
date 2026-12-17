package com.zhurakv.gym_crm.controllers.trainee.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.user.ChangeActivityDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChangeActivityRequest(
        @JsonProperty("username")
        @NotBlank String username,
        @JsonProperty("isActive")
        @NotNull Boolean isActive
) {

    public ChangeActivityDto toDto() {
        return new ChangeActivityDto(this.username, this.isActive);
    }

}
