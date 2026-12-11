package com.zhurakv.gym_crm.repositories;

import com.zhurakv.gym_crm.models.entities.Entity;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public interface Repository<ID extends Serializable, E extends Entity<ID>> {

    @NotNull
    Class<ID> idType();

    @NotNull
    Class<E> entityType();

}
