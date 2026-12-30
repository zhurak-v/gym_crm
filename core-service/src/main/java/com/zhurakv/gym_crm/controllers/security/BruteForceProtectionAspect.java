package com.zhurakv.gym_crm.controllers.security;

import com.zhurakv.gym_crm.models.exceptions.RateLimitException;
import com.zhurakv.gym_crm.services.auth.BruteForceProtectionService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.InetAddress;
import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Aspect
@Component
public class BruteForceProtectionAspect {

    private final BruteForceProtectionService service;

    @Autowired
    public BruteForceProtectionAspect(final BruteForceProtectionService service) {
        this.service = service;
    }

    @Around("@annotation(BruteForceProtected)")
    public Object protect(final ProceedingJoinPoint joinPoint) throws Throwable {
        final InetAddress ip = this.currentIp();

        final Optional<Instant> blockedUntil = this.service.blockedUntil(ip);

        if (blockedUntil.isPresent()) {
            final Instant blockedUntilInstant = blockedUntil.get();
            throw new RateLimitException("Too many attempts. Try again in " + this.formatDuration(blockedUntilInstant) + ".");
        }

        try {
            final Object result = joinPoint.proceed();
            this.service.resetFailedAttempts(ip);
            return result;
        } catch (final Throwable throwable) {
            this.service.recordFailedAttempt(ip);
            throw throwable;
        }
    }

    private String formatDuration(final Instant until) {
        final Duration remaining = Duration.between(Instant.now(), until);
        if (remaining.isNegative() || remaining.isZero()) {
            return "a moment";
        }
        final List<String> parts = new ArrayList<>();
        this.addPart(parts, remaining.toDays(), "day", "days");
        this.addPart(parts, remaining.toHoursPart(), "hour", "hours");
        this.addPart(parts, remaining.toMinutesPart(), "minute", "minutes");
        this.addPart(parts, remaining.toSecondsPart(), "second", "seconds");
        return String.join(" ", parts);
    }

    private void addPart(
            final List<String> parts,
            final long value,
            final String singular,
            final String plural
    ) {
        if (value > 0) {
            parts.add(value + " " + (value == 1 ? singular : plural));
        }
    }

    private InetAddress currentIp() {
        final HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        try {
            return InetAddress.getByName(request.getRemoteAddr());
        } catch (final Exception exception) {
            throw new IllegalStateException("Cannot resolve client IP", exception);
        }
    }

}