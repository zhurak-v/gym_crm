package com.zhurakv.gym_crm.controllers.security;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface BruteForceProtected {
}
