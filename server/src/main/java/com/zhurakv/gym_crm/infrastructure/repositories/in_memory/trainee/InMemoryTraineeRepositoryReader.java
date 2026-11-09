package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainee;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;
import org.springframework.stereotype.Service;

@Service
public class InMemoryTraineeRepositoryReader
        extends InMemoryUserRepositoryReader<Trainee>
        implements TraineeRepositoryReader {

    public InMemoryTraineeRepositoryReader() {
        super(Trainee.class);
    }

}
