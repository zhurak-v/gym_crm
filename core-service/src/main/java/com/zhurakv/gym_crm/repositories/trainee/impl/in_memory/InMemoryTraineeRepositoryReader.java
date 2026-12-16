package com.zhurakv.gym_crm.repositories.trainee.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InMemoryTraineeRepositoryReader
        extends InMemoryRepositoryReader<Long, Trainee>
        implements TraineeRepositoryReader {

    public InMemoryTraineeRepositoryReader() {
        super(Long.class, Trainee.class);
    }

    @Override
    public Optional<Trainee> findByUserId(final Long userId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}