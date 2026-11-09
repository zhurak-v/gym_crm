package com.zhurakv.gym_crm.infrastructure.repositories;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.repositories.Repository;

import java.io.Serializable;

public abstract class AbstractRepository<ID extends Serializable, E extends Entity<ID>>
        implements Repository<ID, E> {

    private final Class<ID> idType;
    private final Class<E> entityType;

    protected AbstractRepository(
            final Class<ID> idType,
            final Class<E> entityType
    ) {
        this.idType = idType;
        this.entityType = entityType;
    }

    @Override
    public Class<ID> idType() {
        return this.idType;
    }

    @Override
    public Class<E> entityType() {
        return this.entityType;
    }

}
