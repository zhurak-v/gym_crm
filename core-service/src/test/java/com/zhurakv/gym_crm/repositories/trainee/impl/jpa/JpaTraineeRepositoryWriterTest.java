package com.zhurakv.gym_crm.repositories.trainee.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriterContract;
import jakarta.persistence.EntityManager;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;

class JpaTraineeRepositoryWriterTest extends JpaRepositoryWriterContract<Trainee> {

    @Override
    protected JpaRepositoryWriter<Long, Trainee> createWriter(final EntityManager entityManager) {
        return new JpaTraineeRepositoryWriter(entityManager);
    }

    @Override
    protected Class<Trainee> expectedEntityType() {
        return Trainee.class;
    }

    @Override
    protected Trainee newEntity(final long id) {
        return trainee(id);
    }

}
