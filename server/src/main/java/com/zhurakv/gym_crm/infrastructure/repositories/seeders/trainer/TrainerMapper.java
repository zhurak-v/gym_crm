package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class TrainerMapper implements Mapper<TrainerSeed, Trainer> {

    private final UserRepositoryReader userRepositoryReader;

    @Autowired
    public TrainerMapper(final UserRepositoryReader userRepositoryReader) {
        this.userRepositoryReader = userRepositoryReader;
    }

    @Override
    public Trainer map(final TrainerSeed seed) {
        return new Trainer(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                this.fetchUser(seed),
                seed.specializations(),
                seed.audiences(),
                seed.hourlyRate()
        );
    }

    private User fetchUser(final TrainerSeed seed) {
        return this.userRepositoryReader.find(seed.userId())
                .orElseThrow(() -> new NotFoundException("User with id " + seed.userId() + " not found"));
    }

}
