package com.zhurakv.gym_crm.adapters.annotations.transport_adapter;

import com.zhurakv.gym_crm.adapters.models.transport_adapters.TransportAdapters;
import jakarta.validation.constraints.NotNull;

import java.lang.annotation.*;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface TransportAdapter {
    @NotNull
    TransportAdapters adapter() default TransportAdapters.HTTP;
}
