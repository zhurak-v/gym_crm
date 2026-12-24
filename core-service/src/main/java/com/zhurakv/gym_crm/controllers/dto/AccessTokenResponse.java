package com.zhurakv.gym_crm.controllers.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccessTokenResponse(
        @JsonProperty("accessToken") String accessToken
) {}
