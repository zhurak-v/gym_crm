package com.zhurakv.gym_crm.controllers.security;

import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final BearerAuthenticator authenticator;

    @Autowired
    public CurrentUserArgumentResolver(final BearerAuthenticator authenticator) {
        this.authenticator = authenticator;
    }

    @Override
    public boolean supportsParameter(final MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
                && UserResult.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            final MethodParameter parameter,
            final ModelAndViewContainer container,
            final NativeWebRequest request,
            final WebDataBinderFactory binderFactory
    ) {
        return this.authenticator.authenticate(request.getNativeRequest(HttpServletRequest.class));
    }

}
