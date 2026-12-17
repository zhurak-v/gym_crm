package com.zhurakv.gym_crm.repositories.impl.seeders.user;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.services.mapper.Mapper;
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
                seed.status(),
                seed.roles(),
                seed.dateOfBirth(),
                seed.address()
        );
    }

}
