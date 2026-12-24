package com.zhurakv.gym_crm.models.dtos.auth;

public record RegistrationResult(
        CredentialsResult credentials,
        AuthResult tokens
) {}
