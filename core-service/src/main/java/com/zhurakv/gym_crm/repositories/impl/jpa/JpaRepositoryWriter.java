package com.zhurakv.gym_crm.repositories.impl.jpa;

import com.zhurakv.gym_crm.models.entities.Entity;
import com.zhurakv.gym_crm.models.exceptions.AppException;
import com.zhurakv.gym_crm.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.repositories.RepositoryWriter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.Instant;
import java.util.function.Function;

public abstract class JpaRepositoryWriter<ID extends Serializable, E extends Entity<ID>>
        extends JpaRepository<ID, E>
        implements RepositoryWriter<ID, E> {

    private static final Logger LOGGER = LoggerFactory.getLogger(JpaRepositoryWriter.class);

    protected JpaRepositoryWriter(
            final Class<ID> idType,
            final Class<E> entityType,
            final EntityManager entityManager
    ) {
        super(idType, entityType, entityManager);
    }

    @Transactional
    protected boolean contains(final ID id) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Long> query = builder.createQuery(Long.class);
        final Root<E> root = query.from(this.entityType());

        query.select(builder.count(root))
                .where(builder.equal(root.get(ID_ATTRIBUTE), id));

        return this.entityManager().createQuery(query).getSingleResult() > 0;
    }

    @Transactional
    protected void requireUnique(final ID id) {
        if (this.contains(id)) {
            throw this.fail(id, "already exists", ConflictException::new);
        }
    }

    @Transactional
    protected E requireExists(final ID id) {
        final E entity = this.entityManager().find(this.entityType(), id);

        if (entity == null) {
            throw this.fail(id, "does not exist", NotFoundException::new);
        }
        return entity;
    }

    @Override
    @Transactional
    public E save(final E entity) {
        this.requireUnique(entity.id());

        this.entityManager().persist(entity);
        this.entityManager().flush();

        return entity;
    }

    @Override
    @Transactional
    public E update(final E entity) {
        this.requireExists(entity.id());

        entity.setUpdatedAt(Instant.now());

        final E merged = this.entityManager().merge(entity);
        this.entityManager().flush();

        return merged;
    }

    @Override
    @Transactional
    public E archive(final ID id) {
        final E entity = this.requireExists(id);

        if (entity.state() == RecordState.ARCHIVED) {
            throw this.fail(id, "is already archived", ConflictException::new);
        }
        entity.setState(RecordState.ARCHIVED);

        return this.update(entity);
    }

    @Override
    @Transactional
    public E delete(final ID id) {
        final E entity = this.requireExists(id);

        this.entityManager().remove(entity);
        this.entityManager().flush();

        return entity;
    }

    private <X extends AppException> X fail(
            final ID id,
            final String reason,
            final Function<String, X> exceptionFactory
    ) {
        final String message = String.format(
                "%s with id '%s' %s",
                this.entityType().getSimpleName(),
                id,
                reason
        );
        LOGGER.warn(
                "Repository write rejected [type={}, id={}]: {}",
                this.entityType().getName(),
                id,
                message
        );
        return exceptionFactory.apply(message);
    }

}