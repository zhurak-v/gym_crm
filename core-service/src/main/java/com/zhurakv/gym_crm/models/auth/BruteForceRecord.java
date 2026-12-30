package com.zhurakv.gym_crm.models.auth;

import com.zhurakv.gym_crm.models.expirable.Expirable;
import com.zhurakv.gym_crm.models.identifiable.Identifiable;

import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;

public final class BruteForceRecord implements Identifiable<InetAddress>, Expirable {

    private final InetAddress ipAddress;
    private final Instant firstRequestAt;
    private final Duration lockDuration;
    private final int attempts;

    public BruteForceRecord(
            final InetAddress ipAddress,
            final Instant firstRequestAt,
            final Duration lockDuration,
            final int attempts
    ) {
        this.ipAddress = ipAddress;
        this.firstRequestAt = firstRequestAt;
        this.lockDuration = lockDuration;
        this.attempts = attempts;
    }

    public InetAddress ipAddress() {
        return this.ipAddress;
    }

    public Instant firstRequestAt() {
        return this.firstRequestAt;
    }

    public Duration lockDuration() {
        return this.lockDuration;
    }

    public int attempts() {
        return this.attempts;
    }

    @Override
    public InetAddress id() {
        return this.ipAddress;
    }

    @Override
    public Instant issuedAt() {
        return this.firstRequestAt;
    }

    @Override
    public Instant expiresAt() {
        return this.firstRequestAt.plus(this.lockDuration);
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BruteForceRecord other)) {
            return false;
        }
        return this.ipAddress.equals(other.ipAddress);
    }

    @Override
    public int hashCode() {
        return this.ipAddress.hashCode();
    }

}