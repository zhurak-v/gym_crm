package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.infrastructure.repositories.AbstractRepository;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public abstract class InMemoryRepository<ID extends Serializable, E extends Entity<ID>>
        extends AbstractRepository<ID, E> {

    protected static final class Storage<ID extends Serializable, E extends Entity<ID>>
            implements Map<ID, E> {

        private final Map<ID, E> indexes;
        private final Map<ID, Long> positions;
        private final Map<Long, ID> reservedPositions;
        private final AtomicLong sequence;

        Storage() {
            this.indexes = new ConcurrentHashMap<>();
            this.positions = new ConcurrentHashMap<>();
            this.reservedPositions = new ConcurrentSkipListMap<>();
            this.sequence = new AtomicLong();
        }

        protected Map<ID, E> indexes() {
            return this.indexes;
        }

        protected Map<ID, Long> positions() {
            return this.positions;
        }

        protected Map<Long, ID> reservedPositions() {
            return this.reservedPositions;
        }

        protected AtomicLong sequence() {
            return this.sequence;
        }

        @Override
        public int size() {
            return this.indexes().size();
        }

        @Override
        public boolean isEmpty() {
            return this.indexes().isEmpty();
        }

        @Override
        public boolean containsKey(final Object key) {
            return this.indexes().containsKey(key);
        }

        @Override
        public boolean containsValue(final Object value) {
            return this.indexes().containsValue(value);
        }

        @Override
        public E get(final Object key) {
            return this.indexes().get(key);
        }

        @Override
        public E put(final ID key, final E value) {
            Objects.requireNonNull(key);
            Objects.requireNonNull(value);

            final AtomicReference<E> previous = new AtomicReference<>();

            this.indexes().compute(key, (id, entity) -> {
                previous.set(entity);

                this.reserve(id);

                return value;
            });

            return previous.get();
        }

        @Override
        public E putIfAbsent(final ID key, final E value) {
            Objects.requireNonNull(key);
            Objects.requireNonNull(value);

            final AtomicReference<E> existing = new AtomicReference<>();

            this.indexes().compute(key, (id, entity) -> {
                if (entity != null) {
                    existing.set(entity);

                    return entity;
                }

                this.reserve(id);

                return value;
            });

            return existing.get();
        }

        @Override
        public E replace(final ID key, final E value) {
            Objects.requireNonNull(key);
            Objects.requireNonNull(value);

            final AtomicReference<E> previous = new AtomicReference<>();

            this.indexes().computeIfPresent(key, (id, entity) -> {
                previous.set(entity);

                this.reserve(id);

                return value;
            });

            return previous.get();
        }

        @Override
        public boolean replace(final ID key, final E oldValue, final E newValue) {
            Objects.requireNonNull(key);
            Objects.requireNonNull(newValue);

            final AtomicBoolean replaced = new AtomicBoolean();

            this.indexes().computeIfPresent(key, (id, entity) -> {
                if (!entity.equals(oldValue)) {
                    return entity;
                }

                replaced.set(true);

                this.reserve(id);

                return newValue;
            });

            return replaced.get();
        }

        @Override
        @SuppressWarnings("unchecked")
        public E remove(final Object key) {
            final AtomicReference<E> removed = new AtomicReference<>();

            this.indexes().computeIfPresent((ID) key, (id, entity) -> {
                removed.set(entity);

                this.release(id);

                return null;
            });

            return removed.get();
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean remove(final Object key, final Object value) {
            final AtomicBoolean removed = new AtomicBoolean();

            this.indexes().computeIfPresent((ID) key, (id, entity) -> {
                if (!entity.equals(value)) {
                    return entity;
                }

                removed.set(true);

                this.release(id);

                return null;
            });

            return removed.get();
        }

        @Override
        public void putAll(final Map<? extends ID, ? extends E> map) {
            map.forEach(this::put);
        }

        @Override
        public void clear() {
            new ArrayList<>(this.indexes().keySet()).forEach(this::remove);
        }

        @Override
        public Set<ID> keySet() {
            return Collections.unmodifiableMap(this.snapshot()).keySet();
        }

        @Override
        public Collection<E> values() {
            return Collections.unmodifiableMap(this.snapshot()).values();
        }

        @Override
        public Set<Entry<ID, E>> entrySet() {
            return Collections.unmodifiableMap(this.snapshot()).entrySet();
        }

        @Override
        public boolean equals(final Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof Map<?, ?>)) {
                return false;
            }

            return this.snapshot().equals(object);
        }

        @Override
        public int hashCode() {
            return this.snapshot().hashCode();
        }

        @Override
        public String toString() {
            return this.snapshot().toString();
        }

        private void reserve(final ID id) {
            final long position = this.sequence().incrementAndGet();
            final Long old = this.positions().put(id, position);

            this.reservedPositions().put(position, id);

            if (old != null) {
                this.reservedPositions().remove(old);
            }
        }

        private void release(final ID id) {
            final Long position = this.positions().remove(id);

            if (position != null) {
                this.reservedPositions().remove(position);
            }
        }

        private Map<ID, E> snapshot() {
            final Map<ID, E> snapshot = new LinkedHashMap<>();

            for (final ID id : this.reservedPositions().values()) {
                final E entity = this.indexes().get(id);

                if (entity != null) {
                    snapshot.put(id, entity);
                }
            }

            return snapshot;
        }

    }

    private static final class StorageProvider {

        final Map<Class<?>, Storage<?, ?>> storages;

        StorageProvider() {
            this.storages = new ConcurrentHashMap<>();
        }

        Storage<?, ?> storage(final Class<?> entityType) {
            return this.storages.computeIfAbsent(entityType, et -> new Storage<>());
        }

    }

    private static final class ProviderHolder {
        static final StorageProvider PROVIDER = new StorageProvider();
    }

    protected InMemoryRepository(
            final Class<ID> idType,
            final Class<E> entityType
    ) {
        super(idType, entityType);
    }

    protected final Storage<ID, E> storage() {
        return this.storage(this.entityType());
    }

    protected final <OID extends Serializable, OE extends Entity<OID>> Storage<OID, OE> storage(
            final Class<OE> entityType
    ) {
        @SuppressWarnings("unchecked")
        final Storage<OID, OE> storage = (Storage<OID, OE>) ProviderHolder.PROVIDER.storage(
                entityType
        );
        return storage;
    }

}