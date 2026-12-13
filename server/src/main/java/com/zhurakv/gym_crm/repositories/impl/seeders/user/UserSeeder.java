package com.zhurakv.gym_crm.repositories.impl.seeders.user;

import com.zhurakv.gym_crm.repositories.impl.seeders.SeedLoader;
import com.zhurakv.gym_crm.repositories.impl.seeders.Seeder;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class UserSeeder implements Seeder {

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
    public String name() {
        return "user";
    }

    @Override
    public void seed(final String path) {
        this.seedLoader.loadSeeds(path, UserSeed.class)
                .stream()
                .map(this.userMapper::map)
                .forEach(this.userRepositoryWriter::save);
    }
}