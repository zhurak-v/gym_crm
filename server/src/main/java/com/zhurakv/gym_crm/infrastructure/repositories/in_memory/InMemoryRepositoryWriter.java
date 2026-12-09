package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.exceptions.AppException;
import com.zhurakv.gym_crm.core.models.exceptions.ConflictException;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.function.Function;

public abstract class InMemoryRepositoryWriter<ID extends Serializable, E extends Entity<ID>>
        extends InMemoryRepository<ID, E>
        implements RepositoryWriter<ID, E> {

    private static final Logger LOGGER = LoggerFactory.getLogger(InMemoryRepositoryWriter.class);

    protected InMemoryRepositoryWriter(
            final Class<ID> idType,
            final Class<E> entityType
    ) {
        super(idType, entityType);
    }

    protected void requireUnique(final Storage<ID, ? super E> storage, final ID id) {
        if (storage.containsKey(id)) {
            throw this.fail(id, "already exists", ConflictException::new);
        }
    }


    protected E requireExists(final Storage<ID, E> storage, final ID id) {
        if (!storage.containsKey(id)) {
            throw this.fail(id, "does not exist", NotFoundException::new);
        }
        return storage.get(id);
    }

    protected E put(final Storage<ID, ? super E> storage, final E entity) {
        final ID id = entity.id();
        storage.put(id, entity);
        return entity;
    }

    @Override
    public E save(final E entity) {
        final Storage<ID, E> storage = this.storage();
        final ID id = entity.id();

        this.requireUnique(storage, id);

        return this.put(storage, entity);
    }

    @Override
    public E update(final E entity) {
        final Storage<ID, E> storage = this.storage();
        final ID id = entity.id();

        this.requireExists(storage, id);

        return this.put(storage, entity);
    }

    @Override
    public E archive(final ID id) {
        final Storage<ID, E> storage = this.storage();

        final E entity = this.requireExists(storage, id);

        if (entity.state() == RecordState.ARCHIVED) {
            throw this.fail(id, "is already archived", ConflictException::new);
        }
        entity.setState(RecordState.ARCHIVED);

        return this.update(entity);
    }

    @Override
    public E delete(final ID id) {
        final Storage<ID, E> storage = this.storage();

        this.requireExists(storage, id);

        return storage.remove(id);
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