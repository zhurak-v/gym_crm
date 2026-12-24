package com.zhurakv.gym_crm.models.entities.trainer;

import com.zhurakv.gym_crm.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;

@Entity
@Table(
        name = "trainers",
        indexes = {
                @Index(name = "idx_trainers_user_id", columnList = "user_id"),
        }
)
public class Trainer extends AbstractEntity<Long> {

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "trainer_specializations",
            joinColumns = @JoinColumn(name = "trainer_id")
    )
    @Column(name = "specialization", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<Specialization> specializations;

    public Trainer(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final RecordState state,
            final User user,
            final Set<Specialization> specializations
    ) {
        super(id, createdAt, updatedAt, state);
        this.user = user;
        this.specializations = specializations;
    }

    public Trainer(
            final Long id,
            final User user,
            final Set<Specialization> specializations
    ) {
        super(id);
        this.user = user;
        this.specializations = specializations;
    }

    protected Trainer() {
        super();
    }

    public User user() {
        return this.user;
    }

    public boolean active() {
        return this.user.active();
    }

    public Set<Specialization> specializations() {
        return Collections.unmodifiableSet(this.specializations);
    }

    public Set<Specialization> setSpecializations(final Set<Specialization> specializations) {
        this.specializations = specializations;
        return Collections.unmodifiableSet(this.specializations);
    }

}
