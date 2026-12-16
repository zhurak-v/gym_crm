package com.zhurakv.gym_crm.repositories.trainer.impl.jpa;

import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryWriter;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public class JpaTrainerRepositoryWriter
        extends JpaRepositoryWriter<Long, Trainer>
        implements TrainerRepositoryWriter {

    public JpaTrainerRepositoryWriter(final EntityManager entityManager) {
        super(Long.class, Trainer.class, entityManager);
    }

}