package com.zhurakv.gym_crm.repositories.training.impl.jpa;

import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriterContract;
import jakarta.persistence.EntityManager;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainee;
import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.training;

class JpaTrainingRepositoryWriterTest extends JpaRepositoryWriterContract<Training> {

    @Override
    protected JpaRepositoryWriter<Long, Training> createWriter(final EntityManager entityManager) {
        return new JpaTrainingRepositoryWriter(entityManager);
    }

    @Override
    protected Class<Training> expectedEntityType() {
        return Training.class;
    }

    @Override
    protected Training newEntity(final long id) {
        return training(id, trainee(id));
    }

}
