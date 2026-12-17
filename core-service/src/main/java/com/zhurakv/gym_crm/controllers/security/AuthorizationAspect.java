package com.zhurakv.gym_crm.controllers.security;

import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
public class AuthorizationAspect {

    private final BearerAuthenticator authenticator;

    @Autowired
    public AuthorizationAspect(final BearerAuthenticator authenticator) {
        this.authenticator = authenticator;
    }

    @Around("@annotation(authorize)")
    public Object authorize(final ProceedingJoinPoint joinPoint, final Authorize authorize) throws Throwable {
        final HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        final UserResult user = this.authenticator.authenticate(request);

        if (!Arrays.asList(authorize.statuses()).contains(user.status())) {
            throw new ForbiddenException("Account status " + user.status() + " is not allowed");
        }
        if (authorize.roles().length > 0 && Arrays.stream(authorize.roles()).noneMatch(user.roles()::contains)) {
            throw new ForbiddenException("Required role: " + Arrays.toString(authorize.roles()));
        }
        return joinPoint.proceed();
    }

}
