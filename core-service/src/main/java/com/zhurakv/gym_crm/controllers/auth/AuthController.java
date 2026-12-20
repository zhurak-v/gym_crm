package com.zhurakv.gym_crm.controllers.auth;

import com.zhurakv.gym_crm.controllers.auth.dtos.AccessTokenResponse;
import com.zhurakv.gym_crm.controllers.auth.dtos.ChangeLoginRequest;
import com.zhurakv.gym_crm.controllers.auth.dtos.LoginRequest;
import com.zhurakv.gym_crm.controllers.common.AuthSessionHelper;
import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.security.BearerAuthenticator;
import com.zhurakv.gym_crm.controllers.security.CurrentUser;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import com.zhurakv.gym_crm.services.auth.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Login, token lifecycle and password management")
public class AuthController {

    private final AuthService authService;
    private final AuthSessionHelper authSessionHelper;

    @Autowired
    public AuthController(final AuthService authService, final AuthSessionHelper authSessionHelper) {
        this.authService = authService;
        this.authSessionHelper = authSessionHelper;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Login",
            description = "Public endpoint. Access token is returned in the body, refresh token in an HttpOnly cookie.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Credentials are valid"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials")
            }
    )
    public ResponseEntity<AccessTokenResponse> login(@Valid @RequestBody final LoginRequest request) {
        return this.authSessionHelper.tokenResponse(this.authService.login(request.toDto()));
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh tokens",
            description = "Public endpoint. Reads the refresh token from the HttpOnly cookie and rotates both tokens.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Tokens refreshed"),
                    @ApiResponse(responseCode = "401", description = "Missing or invalid refresh token")
            }
    )
    public ResponseEntity<AccessTokenResponse> refresh(
            @Parameter(hidden = true)
            @CookieValue(RefreshTokenCookie.NAME) final String refreshToken
    ) {
        return this.authSessionHelper.tokenResponse(this.authService.refresh(refreshToken));
    }

    @PostMapping("/logout")
    @Authorize(statuses = {User.UserStatus.ACTIVE, User.UserStatus.SUSPENDED, User.UserStatus.BANNED})
    @Operation(
            summary = "Logout",
            description = "Revokes the current session and clears the refresh cookie.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Logged out"),
                    @ApiResponse(responseCode = "401", description = "Missing or invalid access token")
            }
    )
    public ResponseEntity<Void> logout(
            @Parameter(hidden = true) @RequestHeader(HttpHeaders.AUTHORIZATION) final String authorization
    ) {
        this.authService.logout(BearerAuthenticator.extractToken(authorization));
        return this.authSessionHelper.clearSessionResponse();
    }

    @PutMapping("/password")
    @Authorize
    @Operation(
            summary = "Change login (password)",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Password changed"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials"),
                    @ApiResponse(responseCode = "403", description = "Password of another user")
            }
    )
    public ResponseEntity<Void> changePassword(
            @Parameter(hidden = true) @CurrentUser final UserResult user,
            @Valid @RequestBody final ChangeLoginRequest request
    ) {
        if (!user.username().equals(request.username())) {
            throw new ForbiddenException("Cannot change password of another user");
        }
        this.authService.changePassword(request.toDto());
        return ResponseEntity.ok().build();
    }

}
