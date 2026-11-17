package com.zhurakv.gym_crm.adapters.annotations.permission;

import jakarta.validation.constraints.NotNull;

import java.lang.annotation.*;

@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Policy {

    @NotNull
    String action();

    boolean allowGuest() default false;

}
