package com.zhurakv.gym_crm.controllers.auth.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccessTokenResponse(
        @JsonProperty("accessToken") String accessToken
) {}
