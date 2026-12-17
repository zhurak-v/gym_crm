package com.zhurakv.gym_crm.models.dtos.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateUserDto(
    @JsonProperty("id")
    @NotNull Long id,
    @JsonProperty("firstName")
    @NotNull String firstName,
    @JsonProperty("lastName")
    @NotNull String lastName,
    @JsonProperty("dateOfBirth")
    LocalDate dateOfBirth,
    @JsonProperty("address")
    String address
) {}
