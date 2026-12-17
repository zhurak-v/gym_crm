package com.zhurakv.gym_crm.repositories.auth.impl.jpa;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Primary
@Repository
public class JpaSessionRepositoryReader
        extends JpaRepositoryReader<Long, Session>
        implements SessionRepositoryReader {

    private static final String USER_ATTRIBUTE = "user";
    private static final String EXPIRES_AT_ATTRIBUTE = "expiresAt";

    public JpaSessionRepositoryReader(final EntityManager entityManager) {
        super(Long.class, Session.class, entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Session> findByUser(final Long userId) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Session> query = builder.createQuery(this.entityType());
        final Root<Session> root = query.from(this.entityType());

        query.select(root)
                .where(builder.equal(root.get(USER_ATTRIBUTE).get(ID_ATTRIBUTE), userId))
                .orderBy(
                        builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                        builder.asc(root.get(ID_ATTRIBUTE))
                );

        return this.entityManager().createQuery(query).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Session> findExpired(final Instant now) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Session> query = builder.createQuery(this.entityType());
        final Root<Session> root = query.from(this.entityType());

        query.select(root).where(builder.lessThanOrEqualTo(root.get(EXPIRES_AT_ATTRIBUTE), now));

        return this.entityManager().createQuery(query).getResultList();
    }

}
