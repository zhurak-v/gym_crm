package com.zhurakv.gym_crm.repositories.trainee.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Primary
@Repository
public class JpaTraineeRepositoryReader
        extends JpaRepositoryReader<Long, Trainee>
        implements TraineeRepositoryReader {

    private static final String USER_ATTRIBUTE = "user";

    public JpaTraineeRepositoryReader(final EntityManager entityManager) {
        super(Long.class, Trainee.class, entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Trainee> findByUserId(final Long userId) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Trainee> query = builder.createQuery(this.entityType());
        final Root<Trainee> root = query.from(this.entityType());

        query.select(root)
                .where(builder.equal(root.get(USER_ATTRIBUTE).get(ID_ATTRIBUTE), userId));

        return this.entityManager().createQuery(query)
                .getResultList()
                .stream()
                .findFirst();
    }

}