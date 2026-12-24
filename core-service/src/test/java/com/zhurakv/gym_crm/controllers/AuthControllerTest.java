package com.zhurakv.gym_crm.controllers;

import com.zhurakv.gym_crm.facades.AuthFacade;
import com.zhurakv.gym_crm.controllers.dto.AccessTokenResponse;
import com.zhurakv.gym_crm.controllers.dto.ChangeLoginRequest;
import com.zhurakv.gym_crm.controllers.dto.LoginRequest;
import com.zhurakv.gym_crm.controllers.common.AuthSessionHelper;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.ChangePasswordDto;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.services.auth.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private AuthController controller;

    @BeforeEach
    void setUp() {
        final AuthSessionHelper helper = new AuthSessionHelper(new RefreshTokenCookie("P7D", false));
        this.controller = new AuthController(new AuthFacade(this.authService), helper);
    }

    @Test
    void loginReturnsAccessTokenInBodyAndRefreshTokenInHttpOnlyCookie() {
        // Arrange
        final LoginRequest request = new LoginRequest("John.Smith", "password12");
        when(this.authService.login(new LoginDto("John.Smith", "password12")))
                .thenReturn(new AuthResult("access", "refresh"));

        // Act
        final ResponseEntity<AccessTokenResponse> response = this.controller.login(request);

        // Assert
        assertEquals(new AccessTokenResponse("access"), response.getBody());
        final String cookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertTrue(cookie.contains("refreshToken=refresh"));
        assertTrue(cookie.contains("HttpOnly"));
    }

    @Test
    void refreshRotatesTokens() {
        // Arrange
        when(this.authService.refresh("old")).thenReturn(new AuthResult("access2", "refresh2"));

        // Act
        final ResponseEntity<AccessTokenResponse> response = this.controller.refresh("old");

        // Assert
        assertEquals("access2", response.getBody().accessToken());
        assertTrue(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE).contains("refreshToken=refresh2"));
    }

    @Test
    void logoutRevokesSessionAndClearsCookie() {
        // Act
        final ResponseEntity<Void> response = this.controller.logout("Bearer access");

        // Assert
        verify(this.authService).logout("access");
        assertTrue(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE).contains("Max-Age=0"));
    }

    @Test
    void changePasswordUpdatesOwnPassword() {
        // Arrange
        final UserResult user = user("John.Smith");
        final ChangeLoginRequest request = new ChangeLoginRequest("John.Smith", "oldPass123", "newPass123");

        // Act
        final ResponseEntity<Void> response = this.controller.changePassword(user, request);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(this.authService).changePassword(new ChangePasswordDto("John.Smith", "oldPass123", "newPass123"));
    }

    @Test
    void changePasswordRejectsChangingPasswordOfAnotherUser() {
        // Arrange
        final UserResult user = user("John.Smith");
        final ChangeLoginRequest request = new ChangeLoginRequest("Jane.Doe", "oldPass123", "newPass123");

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> this.controller.changePassword(user, request));
        verifyNoInteractions(this.authService);
    }

    private static UserResult user(final String username) {
        return new UserResult(
                new EntityResult(1L, Instant.now(), null, RecordState.ACTIVE),
                "John", "Smith", username, User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE), null, null
        );
    }

}
