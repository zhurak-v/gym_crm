package com.zhurakv.gym_crm.controllers.auth;

import com.zhurakv.gym_crm.controllers.auth.dtos.AccessTokenResponse;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.services.auth.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private AuthController controller;

    @BeforeEach
    void setUp() {
        this.controller = new AuthController(this.authService, new RefreshTokenCookie("P7D", false));
    }

    @Test
    void loginReturnsAccessTokenInBodyAndRefreshTokenInHttpOnlyCookie() {
        // Arrange
        final LoginDto dto = new LoginDto("John.Smith", "password12");
        when(this.authService.login(dto)).thenReturn(new AuthResult("access", "refresh"));

        // Act
        final ResponseEntity<AccessTokenResponse> response = this.controller.login(dto);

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

}
