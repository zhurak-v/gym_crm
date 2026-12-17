package com.zhurakv.gym_crm.controllers.auth.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RegistrationResponse(
        @JsonProperty("username") String username,
        @JsonProperty("password") String password,
        @JsonProperty("accessToken") String accessToken
) {}
