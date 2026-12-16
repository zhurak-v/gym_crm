package com.zhurakv.gym_crm.repositories.trainer.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryReader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Primary
@Repository
public class JpaTrainerRepositoryReader
        extends JpaRepositoryReader<Long, Trainer>
        implements TrainerRepositoryReader {

    private static final String USER_ATTRIBUTE = "user";
    private static final String SPECIALIZATIONS_ATTRIBUTE = "specializations";
    private static final String AUDIENCES_ATTRIBUTE = "audiences";
    private static final String TRAINER_ATTRIBUTE = "trainer";
    private static final String STATE_ATTRIBUTE = "state";
    private static final String STARTED_AT_ATTRIBUTE = "startedAt";
    private static final String FINISHED_AT_ATTRIBUTE = "finishedAt";

    public JpaTrainerRepositoryReader(final EntityManager entityManager) {
        super(Long.class, Trainer.class, entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Trainer> findByUserId(final Long userId) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Trainer> query = builder.createQuery(this.entityType());
        final Root<Trainer> root = query.from(this.entityType());

        query.select(root)
                .where(builder.equal(root.get(USER_ATTRIBUTE).get(ID_ATTRIBUTE), userId));

        return this.entityManager().createQuery(query)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> findBySpecializationsAndAudiences(
            final Set<Specialization> specializations,
            final Set<Audience> audiences
    ) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Trainer> query = builder.createQuery(this.entityType());
        final Root<Trainer> root = query.from(this.entityType());

        final List<Predicate> predicates = new ArrayList<>();

        if (!specializations.isEmpty()) {
            final Join<Trainer, Specialization> join = root.join(SPECIALIZATIONS_ATTRIBUTE);
            predicates.add(join.in(specializations));
        }

        if (!audiences.isEmpty()) {
            final Join<Trainer, Audience> join = root.join(AUDIENCES_ATTRIBUTE);
            predicates.add(join.in(audiences));
        }

        query.select(root)
                .distinct(true)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(
                        builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                        builder.asc(root.get(ID_ATTRIBUTE))
                );

        return this.entityManager().createQuery(query).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> findFreeTrainers(
            final Specialization type,
            final Audience audience,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Trainer> query = builder.createQuery(this.entityType());
        final Root<Trainer> root = query.from(this.entityType());

        final Subquery<Long> busy = query.subquery(Long.class);
        final Root<Training> training = busy.from(Training.class);

        busy.select(builder.literal(1L))
                .where(
                        builder.equal(training.get(TRAINER_ATTRIBUTE), root),
                        builder.notEqual(training.get(STATE_ATTRIBUTE), RecordState.ARCHIVED),
                        builder.lessThan(training.get(STARTED_AT_ATTRIBUTE), finishedAt),
                        builder.greaterThan(training.get(FINISHED_AT_ATTRIBUTE), startedAt)
                );

        query.select(root)
                .where(
                        builder.isMember(type, root.<Set<Specialization>>get(SPECIALIZATIONS_ATTRIBUTE)),
                        builder.isMember(audience, root.<Set<Audience>>get(AUDIENCES_ATTRIBUTE)),
                        builder.not(builder.exists(busy))
                )
                .orderBy(
                        builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                        builder.asc(root.get(ID_ATTRIBUTE))
                );

        return this.entityManager().createQuery(query).getResultList();
    }

}