package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.abonement;

import com.zhurakv.gym_crm.core.models.entities.abonement.LimitedAbonement;
import com.zhurakv.gym_crm.core.repositories.abonement.LimitedAbonementRepositoryReader;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryLimitedAbonementRepositoryReader
        extends InMemoryAbonementRepositoryReader<LimitedAbonement>
        implements LimitedAbonementRepositoryReader {

    public InMemoryLimitedAbonementRepositoryReader() {
        super(LimitedAbonement.class);
    }
}
