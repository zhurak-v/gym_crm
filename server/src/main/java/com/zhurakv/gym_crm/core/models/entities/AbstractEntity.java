package com.zhurakv.gym_crm.core.models.entities;

import com.zhurakv.gym_crm.core.models.record.RecordState;

import java.io.Serializable;
import java.time.Instant;
import java.util.Optional;

public abstract class AbstractEntity<ID extends Serializable> implements Entity<ID> {

    private final ID id;
    private final Instant createdAt;
    private Instant updatedAt;
    private RecordState state;

    protected AbstractEntity(
            final ID id,
            final Instant createdAt,
            final Instant updatedAt,
            final RecordState state
    ) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.state = state;
    }

    protected AbstractEntity(final ID id) {
        this(id, Instant.now(), null, RecordState.ACTIVE);
    }

    @Override
    public ID id() {
        return this.id;
    }

    @Override
    public Instant createdAt() {
        return this.createdAt;
    }

    @Override
    public Optional<Instant> updatedAt() {
        return Optional.ofNullable(this.updatedAt);
    }

    @Override
    public Instant setUpdatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this.updatedAt;
    }

    @Override
    public RecordState state() {
        return this.state;
    }

    @Override
    public RecordState setState(final RecordState state) {
        this.state = state;
        return this.state;
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }

        final AbstractEntity<?> entity = (AbstractEntity<?>) o;

        return this.id.equals(entity.id);
    }

}
