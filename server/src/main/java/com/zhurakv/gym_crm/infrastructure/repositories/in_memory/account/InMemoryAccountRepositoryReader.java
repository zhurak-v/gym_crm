package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.repositories.account.AccountRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InMemoryAccountRepositoryReader
        extends InMemoryRepositoryReader<Long, Account>
        implements AccountRepositoryReader {

    public InMemoryAccountRepositoryReader() {
        super(Long.class, Account.class);
    }

    @Override
    public Optional<Account> findByProviderId(final String providerId) {
        return this.storage().values().stream()
                .filter(a -> a.providerId().equals(providerId))
                .findFirst();
    }

    @Override
    public List<Account> findAccountsByUser(final Long userId) {
        return this.storage().values().stream()
                .filter(a -> a.user().id().equals(userId))
                .toList();
    }

}