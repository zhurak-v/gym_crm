package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;

import java.io.Serializable;
import java.util.*;

public abstract class InMemoryRepositoryReader<ID extends Serializable, E extends Entity<ID>>
        extends InMemoryRepository<ID, E>
        implements RepositoryReader<ID, E> {

    protected InMemoryRepositoryReader(
            final Class<ID> idType,
            final Class<E> entityType
    ) {
        super(idType, entityType);
    }

    @Override
    public Optional<E> find(final ID id) {
        return Optional.ofNullable(this.storage().get(id));
    }

    @Override
    public boolean exists(final ID id) {
        return this.storage().containsKey(id);
    }

    @Override
    public boolean archived(final ID id) {
        return this.find(id).map(e -> e.state() == RecordState.ARCHIVED)
                .orElseThrow(() -> new NotFoundException(
                        "Entity with id '%s' does not exist".formatted(id))
                );
    }

    @Override
    public List<E> findAll(final Pagination pagination) {
        return this.storage().reservedPositions().values()
                .stream()
                .map(this.storage()::get)
                .filter(Objects::nonNull)
                .skip(pagination.offset())
                .limit(pagination.length())
                .toList();
    }

    @Override
    public List<E> findAll(final Pagination pagination, final Comparator<? super E> sorter) {
        return this.storage().reservedPositions().values()
                .stream()
                .map(this.storage()::get)
                .filter(Objects::nonNull)
                .sorted(sorter)
                .skip(pagination.offset())
                .limit(pagination.length())
                .toList();
    }

    @Override
    public long count() {
        return this.storage().size();
    }

}
