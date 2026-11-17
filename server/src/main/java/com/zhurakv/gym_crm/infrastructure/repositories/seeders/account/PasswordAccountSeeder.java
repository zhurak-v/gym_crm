package com.zhurakv.gym_crm.infrastructure.repositories.seeders.account;

import com.zhurakv.gym_crm.core.repositories.account.PasswordAccountRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(6)
@Component
public final class PasswordAccountSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/account/password_accounts.json";

    private final PasswordAccountMapper passwordAccountMapper;
    private final PasswordAccountRepositoryWriter passwordAccountRepositoryWriter;
    private final SeedLoader seedLoader;

    @Autowired
    public PasswordAccountSeeder(
            final PasswordAccountMapper passwordAccountMapper,
            final PasswordAccountRepositoryWriter passwordAccountRepositoryWriter,
            final SeedLoader seedLoader
    ) {
        this.passwordAccountMapper = passwordAccountMapper;
        this.passwordAccountRepositoryWriter = passwordAccountRepositoryWriter;
        this.seedLoader = seedLoader;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, PasswordAccountSeed.class)
                .stream()
                .map(this.passwordAccountMapper::map)
                .forEach(this.passwordAccountRepositoryWriter::save);
    }
}
