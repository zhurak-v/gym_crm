package com.zhurakv.gym_crm.repositories.impl.jpa;

import com.zhurakv.gym_crm.models.entities.Entity;
import com.zhurakv.gym_crm.repositories.impl.AbstractRepository;
import jakarta.persistence.EntityManager;

import java.io.Serializable;
import java.util.Objects;

public abstract class JpaRepository<ID extends Serializable, E extends Entity<ID>>
        extends AbstractRepository<ID, E> {

    protected static final String ID_ATTRIBUTE = "id";
    protected static final String CREATED_AT_ATTRIBUTE = "createdAt";

    private final EntityManager entityManager;

    protected JpaRepository(
            final Class<ID> idType,
            final Class<E> entityType,
            final EntityManager entityManager
    ) {
        super(idType, entityType);
        this.entityManager = Objects.requireNonNull(entityManager);
    }

    protected final EntityManager entityManager() {
        return this.entityManager;
    }

}