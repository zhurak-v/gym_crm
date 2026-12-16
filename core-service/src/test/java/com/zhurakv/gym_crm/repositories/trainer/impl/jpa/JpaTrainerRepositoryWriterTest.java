package com.zhurakv.gym_crm.repositories.trainer.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriterContract;
import jakarta.persistence.EntityManager;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainer;

class JpaTrainerRepositoryWriterTest extends JpaRepositoryWriterContract<Trainer> {

    @Override
    protected JpaRepositoryWriter<Long, Trainer> createWriter(final EntityManager entityManager) {
        return new JpaTrainerRepositoryWriter(entityManager);
    }

    @Override
    protected Class<Trainer> expectedEntityType() {
        return Trainer.class;
    }

    @Override
    protected Trainer newEntity(final long id) {
        return trainer(id);
    }

}
