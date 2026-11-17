package com.zhurakv.gym_crm.infrastructure.repositories.seeders.permission;

import com.zhurakv.gym_crm.adapters.annotations.permission.Policy;
import com.zhurakv.gym_crm.adapters.annotations.transport_adapter.TransportAdapter;
import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import com.zhurakv.gym_crm.core.repositories.permission.PermissionRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.permission.PermissionRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import com.zhurakv.gym_crm.infrastructure.services.bean.BeanService;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

@Order(1)
@Component
public final class PermissionSeeder implements Seeder {

    private final PermissionRepositoryReader repositoryReader;
    private final PermissionRepositoryWriter repositoryWriter;
    private final BeanService beanService;
    private final String service;

    @Autowired
    public PermissionSeeder(
            final PermissionRepositoryReader repositoryReader,
            final PermissionRepositoryWriter repositoryWriter,
            final BeanService beanService,
            @Value("${spring.application.name}") final String service
    ) {
        this.repositoryReader = repositoryReader;
        this.repositoryWriter = repositoryWriter;
        this.beanService = beanService;
        this.service = service;
    }

    @Override
    public void seed() {
        final Set<Permission> existingPermissions = new HashSet<>(
                this.repositoryReader.findAll(Pagination.all())
        );

        final Set<Permission> discoveredPermissions = this.findAdapterBeans()
                .stream()
                .flatMap(adapter -> this.findProtectedMethods(adapter).stream())
                .map(this::extractPermission)
                .collect(Collectors.toSet());

        discoveredPermissions.removeAll(existingPermissions);

        discoveredPermissions.forEach(this.repositoryWriter::save);
    }

    private List<Object> findAdapterBeans() {
        return this.beanService.findBeans(b ->
                AnnotatedElementUtils.hasAnnotation(
                        AopUtils.getTargetClass(b),
                        TransportAdapter.class
                )
        );
    }

    private List<Method> findProtectedMethods(final Object adapter) {
        return Arrays.stream(ReflectionUtils.getAllDeclaredMethods(AopUtils.getTargetClass(adapter)))
                .filter(m -> AnnotatedElementUtils.hasAnnotation(m, Policy.class))
                .toList();
    }

    private Permission extractPermission(final Method method) {
        return new Permission(
                UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE,
                this.service,
                AnnotatedElementUtils.findMergedAnnotation(method, Policy.class).action()
        );
    }

    private List<Permission> fetchExistsPermissions() {
        return this.repositoryReader.findAll(Pagination.all());
    }

}
