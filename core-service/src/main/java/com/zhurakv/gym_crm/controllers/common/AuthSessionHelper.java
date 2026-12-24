package com.zhurakv.gym_crm.controllers.common;

import com.zhurakv.gym_crm.controllers.dto.AccessTokenResponse;
import com.zhurakv.gym_crm.controllers.dto.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.RegistrationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Builds HTTP responses with refresh-token cookies for authentication results.
 */
@Component
public class AuthSessionHelper {

    private final RefreshTokenCookie refreshCookie;

    @Autowired
    public AuthSessionHelper(final RefreshTokenCookie refreshCookie) {
        this.refreshCookie = refreshCookie;
    }

    public ResponseEntity<AccessTokenResponse> tokenResponse(final AuthResult result) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, this.refreshCookie.issue(result.refreshToken()))
                .body(new AccessTokenResponse(result.accessToken()));
    }

    public ResponseEntity<Void> clearSessionResponse() {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, this.refreshCookie.clear())
                .build();
    }

    public ResponseEntity<RegistrationResponse> registrationResponse(final RegistrationResult result) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, this.refreshCookie.issue(result.tokens().refreshToken()))
                .body(new RegistrationResponse(
                        result.credentials().username(),
                        result.credentials().password(),
                        result.tokens().accessToken()
                ));
    }

}
