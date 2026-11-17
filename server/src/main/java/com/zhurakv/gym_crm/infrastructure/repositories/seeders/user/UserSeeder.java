package com.zhurakv.gym_crm.infrastructure.repositories.seeders.user;

import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(3)
@Component
public final class UserSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/user/users.json";

    private final SeedLoader seedLoader;
    private final UserMapper userMapper;
    private final UserRepositoryWriter userRepositoryWriter;

    @Autowired
    public UserSeeder(
            final SeedLoader seedLoader,
            final UserMapper userMapper,
            final UserRepositoryWriter userRepositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.userMapper = userMapper;
        this.userRepositoryWriter = userRepositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, UserSeed.class)
                .stream()
                .map(this.userMapper::map)
                .forEach(this.userRepositoryWriter::save);
    }
}