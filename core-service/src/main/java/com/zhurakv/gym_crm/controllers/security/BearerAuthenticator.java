package com.zhurakv.gym_crm.controllers.security;

import com.zhurakv.gym_crm.models.auth.Token;
import com.zhurakv.gym_crm.models.auth.TokenType;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.services.auth.SessionService;
import com.zhurakv.gym_crm.services.auth.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BearerAuthenticator {

    static final String USER_ATTRIBUTE = BearerAuthenticator.class.getName() + ".user";
    private static final String PREFIX = "Bearer ";

    private final TokenService tokenService;
    private final SessionService sessionService;

    @Autowired
    public BearerAuthenticator(final TokenService tokenService, final SessionService sessionService) {
        this.tokenService = tokenService;
        this.sessionService = sessionService;
    }

    public UserResult authenticate(final HttpServletRequest request) {
        final Object cached = request.getAttribute(USER_ATTRIBUTE);
        if (cached instanceof UserResult user) {
            return user;
        }

        final String tokenValue = extractToken(request.getHeader("Authorization"));
        final Token token = this.tokenService.parse(tokenValue, TokenType.ACCESS);
        final UserResult user = this.sessionService.getActive(token.sessionId()).userResult();
        request.setAttribute(USER_ATTRIBUTE, user);
        return user;
    }

    public static String extractToken(final String header) {
        if (header == null || !header.startsWith(PREFIX) || header.substring(PREFIX.length()).isBlank()) {
            throw new UnauthorizedException("Missing or malformed Authorization header");
        }
        return header.substring(PREFIX.length()).trim();
    }

}
