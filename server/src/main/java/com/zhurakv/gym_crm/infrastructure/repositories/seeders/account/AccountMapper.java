package com.zhurakv.gym_crm.infrastructure.repositories.seeders.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class AccountMapper implements Mapper<AccountSeed, Account> {

    private final UserRepositoryReader userRepositoryReader;

    @Autowired
    public AccountMapper(final UserRepositoryReader userRepositoryReader) {
        this.userRepositoryReader = userRepositoryReader;
    }

    @Override
    public Account map(final AccountSeed seed) {
        return new Account(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                seed.providerId(),
                seed.verified(),
                this.fetchUser(seed.userId())
        );
    }

    private User fetchUser(final Long userId) {
        return this.userRepositoryReader.find(userId)
                .orElseThrow(() -> new RuntimeException("User with ID " + userId + " not found"));
    }

}
