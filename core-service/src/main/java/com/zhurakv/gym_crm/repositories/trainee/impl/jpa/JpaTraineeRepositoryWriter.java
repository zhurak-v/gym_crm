package com.zhurakv.gym_crm.repositories.trainee.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryWriter;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public class JpaTraineeRepositoryWriter
        extends JpaRepositoryWriter<Long, Trainee>
        implements TraineeRepositoryWriter {

    public JpaTraineeRepositoryWriter(final EntityManager entityManager) {
        super(Long.class, Trainee.class, entityManager);
    }

}