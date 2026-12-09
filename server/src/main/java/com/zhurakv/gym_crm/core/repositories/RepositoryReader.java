package com.zhurakv.gym_crm.core.repositories;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public interface RepositoryReader<ID extends Serializable, E extends Entity<ID>>
        extends Repository<ID, E> {

    @NotNull
    Optional<E> find(@NotNull final ID id);

    boolean exists(@NotNull final ID id);

    boolean archived(@NotNull final ID id);

    @NotNull
    List<E> findAll(@NotNull final Pagination pagination);

    @NotNull
    List<E> findAll(
            @NotNull final Pagination pagination,
            @NotNull final Comparator<? super E> sorter
    );

    @PositiveOrZero
    long count();

}
