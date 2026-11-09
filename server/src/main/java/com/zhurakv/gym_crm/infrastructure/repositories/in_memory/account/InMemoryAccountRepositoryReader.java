package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.repositories.account.AccountRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;

import java.util.List;
import java.util.Optional;

public class InMemoryAccountRepositoryReader<A extends Account>
        extends InMemoryRepositoryReader<Long, A>
        implements AccountRepositoryReader<A> {

    public InMemoryAccountRepositoryReader(
            final Class<A> entityType
    ) {
        super(Long.class, entityType);
    }

    @Override
    public Optional<A> findByProviderId(final String providerId) {
        return this.storage().values().stream()
                .filter(a -> a.providerId().equals(providerId))
                .findFirst();
    }

    @Override
    public List<Account> findAccountsByUser(final Long userId) {
        return this.storage(Account.class).values().stream()
                .filter(a -> a.user().id().equals(userId))
                .toList();
    }
}
