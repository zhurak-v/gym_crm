package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.abonement;

import com.zhurakv.gym_crm.core.models.entities.abonement.Abonement;
import com.zhurakv.gym_crm.core.models.entities.abonement.LimitedAbonement;
import com.zhurakv.gym_crm.core.repositories.abonement.LimitedAbonementRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryLimitedAbonementRepositoryWriter
        extends InMemoryRepositoryWriter<Long, LimitedAbonement>
        implements LimitedAbonementRepositoryWriter {

    public InMemoryLimitedAbonementRepositoryWriter() {
        super(Long.class, LimitedAbonement.class);
    }

    @Override
    public LimitedAbonement save(final LimitedAbonement entity) {
        final Storage<Long, LimitedAbonement> limitedStorage = this.storage();
        final Storage<Long, Abonement> abonementStorage = this.storage(Abonement.class);

        this.requireUnique(limitedStorage, entity.id());

        this.put(abonementStorage, entity);

        return this.put(limitedStorage, entity);
    }

    @Override
    public LimitedAbonement update(final LimitedAbonement entity) {
        final Storage<Long, LimitedAbonement> limitedStorage = this.storage();
        final Storage<Long, Abonement> abonementStorage = this.storage(Abonement.class);

        this.requireExists(limitedStorage, entity.id());

        this.put(abonementStorage, entity);

        return this.put(limitedStorage, entity);
    }

    @Override
    public LimitedAbonement delete(final Long id) {
        final Storage<Long, LimitedAbonement> limitedStorage = this.storage();
        final Storage<Long, Abonement> abonementStorage = this.storage(Abonement.class);

        this.requireExists(limitedStorage, id);

        abonementStorage.remove(id);

        return limitedStorage.remove(id);
    }

}
