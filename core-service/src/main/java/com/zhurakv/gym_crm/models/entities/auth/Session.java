package com.zhurakv.gym_crm.models.entities.auth;

import com.zhurakv.gym_crm.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.expirable.Expirable;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Optional;

@Entity
@Table(
        name = "sessions",
        indexes = {
                @Index(name = "idx_sessions_user_id", columnList = "user_id")
        }
)
public class Session extends AbstractEntity<Long> implements Expirable {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    public Session(
            final Long id,
            final User user,
            final Instant expiresAt
    ) {
        super(id);
        this.user = user;
        this.expiresAt = expiresAt;
        this.revokedAt = null;
    }

    protected Session() {
        super();
    }

    @Override
    public Instant issuedAt() {
        return this.createdAt();
    }

    @Override
    public Instant expiresAt() {
        return this.expiresAt;
    }

    public Optional<Instant> revokedAt() {
        return Optional.ofNullable(this.revokedAt);
    }

    public boolean revoked() {
        return this.revokedAt != null;
    }

    public Instant revoke() {
        this.revokedAt = Instant.now();
        return this.revokedAt;
    }

    public User user() {
        return this.user;
    }

    public boolean hasRole(final User.Role role) {
        return this.user.roles().contains(role);
    }

}