package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.training;

import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryTrainingRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Training>
        implements TrainingRepositoryWriter {

    public InMemoryTrainingRepositoryWriter() {
        super(Long.class, Training.class);
    }

    @Override
    public Training delete(final Long id) {
        return this.archive(id);
    }

}
