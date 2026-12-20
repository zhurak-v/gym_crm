package com.zhurakv.gym_crm.controllers.auth.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @JsonProperty("username")
        @NotBlank String username,
        @JsonProperty("password")
        @NotBlank String password
) {

    public LoginDto toDto() {
        return new LoginDto(this.username, this.password);
    }

}
