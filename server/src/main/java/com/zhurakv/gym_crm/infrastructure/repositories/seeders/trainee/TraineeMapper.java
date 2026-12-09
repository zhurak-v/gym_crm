package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainee;

import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class TraineeMapper implements Mapper<TraineeSeed, Trainee> {

    private final UserRepositoryReader userRepositoryReader;

    @Autowired
    public TraineeMapper(final UserRepositoryReader userRepositoryReader) {
        this.userRepositoryReader = userRepositoryReader;
    }

    @Override
    public Trainee map(final TraineeSeed seed) {
        return new Trainee(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                seed.state(),
                this.fetchUser(seed)
        );
    }

    private User fetchUser(final TraineeSeed seed) {
        return this.userRepositoryReader.find(seed.userId())
                .orElseThrow(() -> new NotFoundException("User with id " + seed.userId() + " not found"));
    }

}
