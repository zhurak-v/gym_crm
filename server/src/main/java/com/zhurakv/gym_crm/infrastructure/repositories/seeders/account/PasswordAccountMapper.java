package com.zhurakv.gym_crm.infrastructure.repositories.seeders.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.repositories.account.AccountRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class PasswordAccountMapper implements Mapper<PasswordAccountSeed, PasswordAccount> {

    private final AccountRepositoryReader accountRepositoryReader;

    @Autowired
    public PasswordAccountMapper(final AccountRepositoryReader accountRepositoryReader) {
        this.accountRepositoryReader = accountRepositoryReader;
    }

    @Override
    public PasswordAccount map(final PasswordAccountSeed seed) {
        return new PasswordAccount(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                this.fetchAccount(seed.accountId()),
                seed.password()
        );
    }

    private Account fetchAccount(final Long accountId) {
        return this.accountRepositoryReader.find(accountId)
                .orElseThrow(() -> new RuntimeException("Account with ID " + accountId + " not found"));
    }

}
