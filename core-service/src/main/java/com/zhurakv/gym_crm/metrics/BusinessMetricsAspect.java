package com.zhurakv.gym_crm.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 1)
public class BusinessMetricsAspect {

    private final MeterRegistry registry;

    @Autowired
    public BusinessMetricsAspect(final MeterRegistry registry) {
        this.registry = registry;
    }

    @Around("execution(* com.zhurakv.gym_crm.services.auth.AuthService.login(..))")
    public Object countLogin(final ProceedingJoinPoint joinPoint) throws Throwable {
        return this.count(joinPoint, "gym.auth.logins");
    }

    @Around("execution(* com.zhurakv.gym_crm.services.auth.AuthService.changePassword(..))")
    public Object countPasswordChange(final ProceedingJoinPoint joinPoint) throws Throwable {
        return this.count(joinPoint, "gym.auth.password.changes");
    }

    @Around("execution(* com.zhurakv.gym_crm.services.auth.AuthService.register(..)) && args(com.zhurakv.gym_crm.models.dtos.auth.RegisterTraineeDto)")
    public Object countTraineeRegistration(final ProceedingJoinPoint joinPoint) throws Throwable {
        return this.count(joinPoint, "gym.registrations", "type", "trainee");
    }

    @Around("execution(* com.zhurakv.gym_crm.services.auth.AuthService.register(..)) && args(com.zhurakv.gym_crm.models.dtos.auth.RegisterTrainerDto)")
    public Object countTrainerRegistration(final ProceedingJoinPoint joinPoint) throws Throwable {
        return this.count(joinPoint, "gym.registrations", "type", "trainer");
    }

    @Around("execution(* com.zhurakv.gym_crm.services.training.TrainingService.add(..)) || execution(* com.zhurakv.gym_crm.services.training.TrainingService.create(..))")
    public Object countTrainingCreation(final ProceedingJoinPoint joinPoint) throws Throwable {
        return this.count(joinPoint, "gym.trainings.created");
    }

    @AfterReturning("execution(* com.zhurakv.gym_crm.services.auth.BruteForceProtectionService.recordFailedAttempt(..))")
    public void countFailedAttempt() {
        this.registry.counter("gym.auth.failed.attempts").increment();
    }

    private Object count(
            final ProceedingJoinPoint joinPoint,
            final String name,
            final String... tags
    ) throws Throwable {
        String result = "failure";
        try {
            final Object value = joinPoint.proceed();
            result = "success";
            return value;
        } finally {
            this.registry.counter(name, Tags.of(tags).and("result", result)).increment();
        }
    }

}
