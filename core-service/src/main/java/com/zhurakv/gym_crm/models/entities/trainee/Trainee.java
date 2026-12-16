package com.zhurakv.gym_crm.models.entities.trainee;

import com.zhurakv.gym_crm.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "trainees",
        indexes = {
                @Index(name = "idx_trainees_user_id", columnList = "user_id")
        }
)
public class Trainee extends AbstractEntity<Long> {

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    public Trainee(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final RecordState state,
            final User user
    ) {
        super(id, createdAt, updatedAt, state);
        this.user = user;
    }

    public Trainee(
            final Long id,
            final User user
    ) {
        super(id);
        this.user = user;
    }

    protected Trainee() {
        super();
    }

    public User user() {
        return this.user;
    }

    public boolean active() {
        return this.user.active();
    }

}