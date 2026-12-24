package com.zhurakv.gym_crm.controllers.security;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenCookie {

    public static final String NAME = "refreshToken";
    private static final String PATH = "/v1/auth";

    private final Duration maxAge;
    private final boolean secure;

    @Autowired
    public RefreshTokenCookie(
            @Value("${app.auth.token.lifetime.refresh}") final String lifetime,
            @Value("${app.auth.cookie.secure:false}") final boolean secure
    ) {
        this.maxAge = Duration.parse(lifetime);
        this.secure = secure;
    }

    public String issue(final String refreshToken) {
        return this.build(refreshToken, this.maxAge);
    }

    public String clear() {
        return this.build("", Duration.ZERO);
    }

    private String build(final String value, final Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(this.secure)
                .sameSite("Strict")
                .path(PATH)
                .maxAge(maxAge)
                .build()
                .toString();
    }

}
