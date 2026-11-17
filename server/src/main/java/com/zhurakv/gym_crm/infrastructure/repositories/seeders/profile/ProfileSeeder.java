package com.zhurakv.gym_crm.infrastructure.repositories.seeders.profile;

import com.zhurakv.gym_crm.core.repositories.profile.ProfileRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(4)
@Component
public final class ProfileSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/profile/profiles.json";

    private final SeedLoader seedLoader;
    private final ProfileMapper profileMapper;
    private final ProfileRepositoryWriter profileRepositoryWriter;

    @Autowired
    public ProfileSeeder(
            final SeedLoader seedLoader,
            final ProfileMapper profileMapper,
            final ProfileRepositoryWriter profileRepositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.profileMapper = profileMapper;
        this.profileRepositoryWriter = profileRepositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, ProfileSeed.class)
                .stream()
                .map(this.profileMapper::map)
                .forEach(this.profileRepositoryWriter::save);
    }
}