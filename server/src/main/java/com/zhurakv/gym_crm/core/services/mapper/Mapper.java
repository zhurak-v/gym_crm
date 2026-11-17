package com.zhurakv.gym_crm.core.services.mapper;

public interface Mapper<T, R> {
    R map(final T source);
}
