package com.zhurakv.gym_crm.core.repositories;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public interface RepositoryWriter<ID extends Serializable, E extends Entity<ID>>
        extends Repository<ID, E> {

    @NotNull
    E save(final E entity);

    @NotNull
    E delete(@NotNull final ID id);

    @NotNull
    E archive(@NotNull final ID id);

    @NotNull
    E update(@NotNull final E entity);

}
