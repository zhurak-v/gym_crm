package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.abonement;

import com.zhurakv.gym_crm.core.models.entities.abonement.Abonement;
import com.zhurakv.gym_crm.core.repositories.abonement.AbonementRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;

public class InMemoryAbonementRepositoryReader<A extends Abonement>
        extends InMemoryRepositoryReader<Long, A>
        implements AbonementRepositoryReader<A> {

    public InMemoryAbonementRepositoryReader(final Class<A> entityType) {
        super(Long.class, entityType);
    }

}
