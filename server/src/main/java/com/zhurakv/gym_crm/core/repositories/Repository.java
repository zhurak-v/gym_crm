package com.zhurakv.gym_crm.core.repositories;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public interface Repository<ID extends Serializable, E extends Entity<ID>> {

    @NotNull
    Class<ID> idType();

    @NotNull
    Class<E> entityType();

}
