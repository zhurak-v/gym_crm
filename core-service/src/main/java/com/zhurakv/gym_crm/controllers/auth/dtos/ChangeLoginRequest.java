package com.zhurakv.gym_crm.controllers.auth.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.auth.ChangePasswordDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeLoginRequest(
        @JsonProperty("username")
        @NotBlank String username,
        @JsonProperty("oldPassword")
        @NotBlank @Size(min = 10, max = 10) String oldPassword,
        @JsonProperty("newPassword")
        @NotBlank @Size(min = 10, max = 10) String newPassword
) {

    public ChangePasswordDto toDto() {
        return new ChangePasswordDto(this.username, this.oldPassword, this.newPassword);
    }

}
