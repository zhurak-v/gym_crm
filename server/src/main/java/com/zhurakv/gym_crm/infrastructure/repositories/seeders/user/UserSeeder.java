package com.zhurakv.gym_crm.infrastructure.repositories.seeders.user;

import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(3)
@Component
public final class UserSeeder implements Seeder {

    private static final Logger log = LoggerFactory.getLogger(UserSeeder.class);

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
        log.info("Starting user seeding from '{}'", SEED_FILE_PATH);

        final var users = this.seedLoader.loadSeeds(SEED_FILE_PATH, UserSeed.class);

        log.info("Loaded {} user seeds", users.size());

        users.stream()
                .map(this.userMapper::map)
                .forEach(this.userRepositoryWriter::save);

        log.info("Successfully seeded {} users", users.size());
    }
}