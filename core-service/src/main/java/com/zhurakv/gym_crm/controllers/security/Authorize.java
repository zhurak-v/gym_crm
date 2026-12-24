package com.zhurakv.gym_crm.controllers.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Authorize {

    @NotNull
    User.Role[] roles() default {};

    @NotNull
    User.UserStatus[] statuses() default {User.UserStatus.ACTIVE};

}
