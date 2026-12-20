package com.zhurakv.gym_crm.controllers.common;

import com.zhurakv.gym_crm.controllers.auth.dtos.AccessTokenResponse;
import com.zhurakv.gym_crm.controllers.auth.dtos.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.CredentialsResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterTraineeDto;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterTrainerDto;
import com.zhurakv.gym_crm.services.auth.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Builds authenticated HTTP responses with refresh-token cookies and handles registration login flow.
 */
@Component
public class AuthSessionHelper {

    private final AuthService authService;
    private final RefreshTokenCookie refreshCookie;

    @Autowired
    public AuthSessionHelper(final AuthService authService, final RefreshTokenCookie refreshCookie) {
        this.authService = authService;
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

    public ResponseEntity<RegistrationResponse> registerTrainee(final RegisterTraineeDto dto) {
        return this.registerAndLogin(this.authService.register(dto));
    }

    public ResponseEntity<RegistrationResponse> registerTrainer(final RegisterTrainerDto dto) {
        return this.registerAndLogin(this.authService.register(dto));
    }

    private ResponseEntity<RegistrationResponse> registerAndLogin(final CredentialsResult credentials) {
        final AuthResult tokens = this.authService.login(
                new LoginDto(credentials.username(), credentials.password())
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, this.refreshCookie.issue(tokens.refreshToken()))
                .body(new RegistrationResponse(
                        credentials.username(),
                        credentials.password(),
                        tokens.accessToken()
                ));
    }

}
