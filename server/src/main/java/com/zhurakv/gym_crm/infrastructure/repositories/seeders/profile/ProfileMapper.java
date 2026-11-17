package com.zhurakv.gym_crm.infrastructure.repositories.seeders.profile;

import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class ProfileMapper implements Mapper<ProfileSeed, Profile> {

    private final UserRepositoryReader userRepositoryReader;

    @Autowired
    public ProfileMapper(final UserRepositoryReader userRepositoryReader) {
        this.userRepositoryReader = userRepositoryReader;
    }

    @Override
    public Profile map(final ProfileSeed seed) {
        return new Profile(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                this.fetchUser(seed.userId()),
                seed.firstName(),
                seed.lastName(),
                seed.biography(),
                seed.birthDate(),
                seed.avatarUrl(),
                seed.address()
        );
    }

    private User fetchUser(final Long userId) {
        return this.userRepositoryReader.find(userId)
                .orElseThrow(() -> new RuntimeException("User with ID " + userId + " not found"));
    }

}
