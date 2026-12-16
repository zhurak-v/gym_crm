package com.zhurakv.gym_crm.repositories.impl.jpa;

import com.zhurakv.gym_crm.models.entities.Entity;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.models.pagination.Pagination;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public abstract class JpaRepositoryReader<ID extends Serializable, E extends Entity<ID>>
        extends JpaRepository<ID, E>
        implements RepositoryReader<ID, E> {

    protected JpaRepositoryReader(
            final Class<ID> idType,
            final Class<E> entityType,
            final EntityManager entityManager
    ) {
        super(idType, entityType, entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<E> find(final ID id) {
        return Optional.ofNullable(this.entityManager().find(this.entityType(), id));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(final ID id) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Long> query = builder.createQuery(Long.class);
        final Root<E> root = query.from(this.entityType());

        query.select(builder.count(root))
                .where(builder.equal(root.get(ID_ATTRIBUTE), id));

        return this.entityManager().createQuery(query).getSingleResult() > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean archived(final ID id) {
        return this.find(id).map(e -> e.state() == RecordState.ARCHIVED)
                .orElseThrow(() -> new NotFoundException(
                        "Entity with id '%s' does not exist".formatted(id))
                );
    }

    @Override
    @Transactional(readOnly = true)
    public List<E> findAll(final Pagination pagination) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<E> query = builder.createQuery(this.entityType());
        final Root<E> root = query.from(this.entityType());

        query.select(root).orderBy(
                builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                builder.asc(root.get(ID_ATTRIBUTE))
        );

        final TypedQuery<E> typed = this.entityManager().createQuery(query);
        typed.setFirstResult((int) pagination.offset());
        typed.setMaxResults((int) pagination.length());

        return typed.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<E> findAll(final Pagination pagination, final Comparator<? super E> sorter) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<E> query = builder.createQuery(this.entityType());
        final Root<E> root = query.from(this.entityType());

        query.select(root).orderBy(
                builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                builder.asc(root.get(ID_ATTRIBUTE))
        );

        return this.entityManager().createQuery(query).getResultList()
                .stream()
                .sorted(sorter)
                .skip(pagination.offset())
                .limit(pagination.length())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<Long> query = builder.createQuery(Long.class);
        final Root<E> root = query.from(this.entityType());

        query.select(builder.count(root));

        return this.entityManager().createQuery(query).getSingleResult();
    }

}