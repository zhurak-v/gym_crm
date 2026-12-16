package com.zhurakv.gym_crm.services.auth;

import com.zhurakv.gym_crm.models.auth.Token;
import com.zhurakv.gym_crm.models.auth.TokenSubject;
import com.zhurakv.gym_crm.models.auth.TokenType;
import jakarta.validation.constraints.NotNull;

public interface TokenService {

    @NotNull
    String generate(@NotNull final TokenSubject subject, @NotNull final TokenType type);

    @NotNull
    Token parse(@NotNull final String token, @NotNull final TokenType expectedType);

}
