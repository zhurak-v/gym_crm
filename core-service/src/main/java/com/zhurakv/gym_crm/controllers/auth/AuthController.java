package com.zhurakv.gym_crm.controllers.auth;

import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.auth.dtos.AccessTokenResponse;
import com.zhurakv.gym_crm.controllers.security.CurrentUser;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.controllers.auth.dtos.ChangeLoginRequest;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Login and password management")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenCookie refreshCookie;

    @Autowired
    public AuthController(final AuthService authService, final RefreshTokenCookie refreshCookie) {
        this.authService = authService;
        this.refreshCookie = refreshCookie;
    }

    private ResponseEntity<AccessTokenResponse> tokens(final AuthResult result) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, this.refreshCookie.issue(result.refreshToken()))
                .body(new AccessTokenResponse(result.accessToken()));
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
    public ResponseEntity<AccessTokenResponse> login(@Valid @RequestBody final LoginDto request) {
        return this.tokens(this.authService.login(request));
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
        return this.tokens(this.authService.refresh(refreshToken));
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
        this.authService.logout(authorization.substring("Bearer ".length()).trim());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, this.refreshCookie.clear())
                .build();
    }

    @PutMapping("/password")
    @Operation(
            summary = "Change login (password)",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Password changed"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials"),
                    @ApiResponse(responseCode = "403", description = "Password of another user")
            }
    )
    @Authorize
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
