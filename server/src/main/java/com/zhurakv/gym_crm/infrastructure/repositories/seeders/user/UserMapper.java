package com.zhurakv.gym_crm.infrastructure.repositories.seeders.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.stereotype.Component;

@Component
public final class UserMapper implements Mapper<UserSeed, User> {

    @Override
    public User map(final UserSeed seed) {
        return new User(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                seed.state(),
                seed.firstName(),
                seed.lastName(),
                seed.username(),
                seed.password(),
                seed.status()
        );
    }

}
