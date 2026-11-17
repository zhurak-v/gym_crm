package com.zhurakv.gym_crm.infrastructure.services.bean;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

@Service
public final class BeanService {

    private final ApplicationContext context;

    @Autowired
    public BeanService(final ApplicationContext context) {
        this.context = context;
    }

    public List<Object> findBeans(final Predicate<Object> predicate) {
        return Arrays.stream(this.context.getBeanDefinitionNames())
                .map(this.context::getBean)
                .filter(predicate)
                .toList();
    }

}
