package com.zhurakv.gym_crm.services.auth;

import jakarta.validation.constraints.NotNull;

import java.net.InetAddress;
import java.time.Instant;
import java.util.Optional;

public interface BruteForceProtectionService {

    void recordFailedAttempt(@NotNull final InetAddress ipAddress);

    void resetFailedAttempts(@NotNull final InetAddress ipAddress);

    boolean blocked(@NotNull final InetAddress ipAddress);

    @NotNull
    Optional<Instant> blockedUntil(@NotNull final InetAddress ipAddress);

}
