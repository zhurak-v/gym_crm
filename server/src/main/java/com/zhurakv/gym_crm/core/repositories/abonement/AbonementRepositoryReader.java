package com.zhurakv.gym_crm.core.repositories.abonement;

import com.zhurakv.gym_crm.core.models.entities.abonement.Abonement;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;

public interface AbonementRepositoryReader<A extends Abonement> extends RepositoryReader<Long, A> {
}
