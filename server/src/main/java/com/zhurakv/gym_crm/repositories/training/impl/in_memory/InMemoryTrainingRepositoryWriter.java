package com.zhurakv.gym_crm.repositories.training.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryWriter;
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
