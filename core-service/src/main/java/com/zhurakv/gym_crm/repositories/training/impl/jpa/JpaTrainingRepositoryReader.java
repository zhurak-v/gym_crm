package com.zhurakv.gym_crm.repositories.training.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryReader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;


@Primary
@Repository
public class JpaTrainingRepositoryReader
        extends JpaRepositoryReader<Long, Training>
        implements TrainingRepositoryReader {

    private static final String TRAINER_ATTRIBUTE = "trainer";
    private static final String TRAINEE_ATTRIBUTE = "trainee";
    private static final String STARTED_AT_ATTRIBUTE = "startedAt";
    private static final String TYPE_ATTRIBUTE = "type";

    public JpaTrainingRepositoryReader(final EntityManager entityManager) {
        super(Long.class, Training.class, entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findByTrainee(final Long id) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Training> query = builder.createQuery(this.entityType());
        final Root<Training> root = query.from(this.entityType());

        query.select(root)
                .where(builder.equal(root.get(TRAINEE_ATTRIBUTE).get(ID_ATTRIBUTE), id))
                .orderBy(
                        builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                        builder.asc(root.get(ID_ATTRIBUTE))
                );

        return this.entityManager().createQuery(query).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findByTrainer(final Long id) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Training> query = builder.createQuery(this.entityType());
        final Root<Training> root = query.from(this.entityType());

        query.select(root)
                .where(builder.equal(root.get(TRAINER_ATTRIBUTE).get(ID_ATTRIBUTE), id))
                .orderBy(
                        builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                        builder.asc(root.get(ID_ATTRIBUTE))
                );

        return this.entityManager().createQuery(query).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findByCriteria(
            final Long trainerId,
            final Long traineeId,
            final LocalDate fromDate,
            final LocalDate toDate,
            final Specialization specialization
    ) {
        if (trainerId == null && traineeId == null) {
            return List.of();
        }

        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Training> query = builder.createQuery(this.entityType());
        final Root<Training> root = query.from(this.entityType());

        final List<Predicate> predicates = new ArrayList<>();

        if (trainerId != null) {
            predicates.add(builder.equal(
                    root.get(TRAINER_ATTRIBUTE).get(ID_ATTRIBUTE),
                    trainerId
            ));
        }

        if (traineeId != null) {
            predicates.add(builder.equal(
                    root.get(TRAINEE_ATTRIBUTE).get(ID_ATTRIBUTE),
                    traineeId
            ));
        }

        if (fromDate != null) {
            predicates.add(builder.greaterThanOrEqualTo(
                    root.get(STARTED_AT_ATTRIBUTE),
                    fromDate.atStartOfDay(ZoneOffset.UTC).toInstant()
            ));
        }

        if (toDate != null) {
            predicates.add(builder.lessThan(
                    root.get(STARTED_AT_ATTRIBUTE),
                    toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()
            ));
        }

        if (specialization != null) {
            predicates.add(builder.equal(
                    root.get(TYPE_ATTRIBUTE),
                    specialization
            ));
        }

        query.select(root)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(
                        builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                        builder.asc(root.get(ID_ATTRIBUTE))
                );

        return this.entityManager().createQuery(query).getResultList();
    }

}