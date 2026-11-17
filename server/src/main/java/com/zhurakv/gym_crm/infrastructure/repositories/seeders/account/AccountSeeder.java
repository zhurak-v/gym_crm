package com.zhurakv.gym_crm.infrastructure.repositories.seeders.account;

import com.zhurakv.gym_crm.core.repositories.account.AccountRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(5)
@Component
public final class AccountSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/account/accounts.json";

    private final SeedLoader seedLoader;
    private final AccountMapper accountMapper;
    private final AccountRepositoryWriter accountRepositoryWriter;

    @Autowired
    public AccountSeeder(
            final SeedLoader seedLoader,
            final AccountMapper accountMapper,
            final AccountRepositoryWriter accountRepositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.accountMapper = accountMapper;
        this.accountRepositoryWriter = accountRepositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, AccountSeed.class)
                .stream()
                .map(this.accountMapper::map)
                .forEach(this.accountRepositoryWriter::save);
    }
}
