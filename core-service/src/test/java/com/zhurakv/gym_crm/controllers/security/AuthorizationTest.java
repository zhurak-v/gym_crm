package com.zhurakv.gym_crm.controllers.security;

import com.zhurakv.gym_crm.models.auth.Token;
import com.zhurakv.gym_crm.models.auth.TokenType;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.auth.SessionResult;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.services.auth.SessionService;
import com.zhurakv.gym_crm.services.auth.TokenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.core.MethodParameter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.request.ServletWebRequest;

import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorizationTest {

    @Mock
    private TokenService tokenService;
    @Mock
    private SessionService sessionService;

    private BearerAuthenticator authenticator;
    private SecuredResource resource;
    private MockHttpServletRequest request;

    public static class SecuredResource {

        @Authorize
        public String anyRole() {
            return "ok";
        }

        @Authorize(roles = User.Role.TRAINER)
        public String trainerOnly() {
            return "ok";
        }

        @Authorize(statuses = {User.UserStatus.ACTIVE, User.UserStatus.SUSPENDED})
        public String suspendedAllowed() {
            return "ok";
        }

        public void withCurrentUser(@CurrentUser final UserResult user) {
        }

    }

    @BeforeEach
    void setUp() {
        this.authenticator = new BearerAuthenticator(this.tokenService, this.sessionService);
        final AspectJProxyFactory factory = new AspectJProxyFactory(new SecuredResource());
        factory.setProxyTargetClass(true);
        factory.addAspect(new AuthorizationAspect(this.authenticator));
        this.resource = factory.getProxy();

        this.request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(this.request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void missingAuthorizationHeaderIsUnauthorized() {
        // Act & Assert
        assertThrows(UnauthorizedException.class, () -> this.resource.anyRole());
    }

    @Test
    void malformedAuthorizationHeaderIsUnauthorized() {
        // Arrange
        this.request.addHeader("Authorization", "Basic abc");

        // Act & Assert
        assertThrows(UnauthorizedException.class, () -> this.resource.anyRole());
    }

    @Test
    void validTokenPassesWhenNoRolesRequired() {
        // Arrange
        this.stubSession(Set.of(User.Role.TRAINEE));

        // Act & Assert
        assertEquals("ok", this.resource.anyRole());
    }

    @Test
    void missingRoleIsForbidden() {
        // Arrange
        this.stubSession(Set.of(User.Role.TRAINEE));

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> this.resource.trainerOnly());
    }

    @Test
    void matchingRolePasses() {
        // Arrange
        this.stubSession(Set.of(User.Role.TRAINER));

        // Act & Assert
        assertEquals("ok", this.resource.trainerOnly());
    }

    @Test
    void argumentResolverSuppliesAuthenticatedUser() throws Exception {
        // Arrange
        final UserResult user = this.stubSession(Set.of(User.Role.TRAINER));
        final CurrentUserArgumentResolver resolver = new CurrentUserArgumentResolver(this.authenticator);
        final MethodParameter parameter = new MethodParameter(
                SecuredResource.class.getMethod("withCurrentUser", UserResult.class), 0
        );

        // Act
        final Object resolved = resolver.resolveArgument(parameter, null, new ServletWebRequest(this.request), null);

        // Assert
        assertTrue(resolver.supportsParameter(parameter));
        assertSame(user, resolved);
    }

    @Test
    void argumentResolverIgnoresParametersWithoutAnnotation() throws Exception {
        // Arrange
        final CurrentUserArgumentResolver resolver = new CurrentUserArgumentResolver(this.authenticator);
        final MethodParameter parameter = new MethodParameter(Object.class.getMethod("equals", Object.class), 0);

        // Act & Assert
        assertFalse(resolver.supportsParameter(parameter));
    }

    private UserResult stubSession(final Set<User.Role> roles) {
        return this.stubSession(roles, User.UserStatus.ACTIVE);
    }

    private UserResult stubSession(final Set<User.Role> roles, final User.UserStatus status) {
        this.request.addHeader("Authorization", "Bearer token");
        final UserResult user = new UserResult(
                new EntityResult(1L, Instant.now(), null, RecordState.ACTIVE),
                "John", "Smith", "John.Smith", status, roles, null, null
        );
        when(this.tokenService.parse("token", TokenType.ACCESS))
                .thenReturn(new Token(1L, 7L, Instant.now(), Instant.now().plusSeconds(60)));
        when(this.sessionService.getActive(7L)).thenReturn(new SessionResult(
                new EntityResult(7L, Instant.now(), null, RecordState.ACTIVE),
                user, Instant.now().plusSeconds(60), null
        ));
        return user;
    }

    @Test
    void inactiveUserIsForbiddenByDefault() {
        // Arrange
        this.stubSession(Set.of(User.Role.TRAINEE), User.UserStatus.SUSPENDED);

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> this.resource.anyRole());
    }

    @Test
    void explicitlyAllowedStatusPasses() {
        // Arrange
        this.stubSession(Set.of(User.Role.TRAINEE), User.UserStatus.SUSPENDED);

        // Act & Assert
        assertEquals("ok", this.resource.suspendedAllowed());
    }

}
