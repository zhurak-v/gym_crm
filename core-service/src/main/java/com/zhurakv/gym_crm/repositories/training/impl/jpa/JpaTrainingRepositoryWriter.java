package com.zhurakv.gym_crm.repositories.training.impl.jpa;

import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryWriter;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public class JpaTrainingRepositoryWriter
        extends JpaRepositoryWriter<Long, Training>
        implements TrainingRepositoryWriter {

    public JpaTrainingRepositoryWriter(final EntityManager entityManager) {
        super(Long.class, Training.class, entityManager);
    }

}