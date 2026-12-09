package com.zhurakv.gym_crm.core.models.entities.trainer;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.record.RecordState;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class Trainer extends AbstractEntity<Long> {

    private final User user;
    private Set<Specialization> specializations;
    private Set<Audience> audiences;

    public Trainer(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final RecordState state,
            final User user,
            final Set<Specialization> specializations,
            final Set<Audience> audiences
    ) {
        super(id, createdAt, updatedAt, state);
        this.user = user;
        this.specializations = specializations;
        this.audiences = audiences;
    }

    public Trainer(
            final Long id,
            final User user,
            final Set<Specialization> specializations,
            final Set<Audience> audiences
    ) {
        super(id);
        this.user = user;
        this.specializations = specializations;
        this.audiences = audiences;
    }

    public User user() {
        return this.user;
    }

    public Set<Specialization> specializations() {
        return Collections.unmodifiableSet(this.specializations);
    }

    public Set<Specialization> setSpecializations(final Set<Specialization> specializations) {
        this.specializations = specializations;
        return Collections.unmodifiableSet(this.specializations);
    }

    public Set<Audience> audiences() {
        return Collections.unmodifiableSet(this.audiences);
    }

    public Set<Audience> setAudiences(final Set<Audience> audiences) {
        this.audiences = audiences;
        return Collections.unmodifiableSet(this.audiences);
    }

}
