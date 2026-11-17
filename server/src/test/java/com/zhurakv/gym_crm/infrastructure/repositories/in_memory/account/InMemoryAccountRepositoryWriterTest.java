package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.account;

class InMemoryAccountRepositoryWriterTest extends InMemoryRepositoryWriterContract<Account> {

    private final InMemoryAccountRepositoryWriter writer = new InMemoryAccountRepositoryWriter();
    private final InMemoryAccountRepositoryReader reader = new InMemoryAccountRepositoryReader();
    private final InMemoryUserRepositoryReader userReader = new InMemoryUserRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Account> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Account> reader() {
        return this.reader;
    }

    @Override
    protected Class<Account> expectedEntityType() {
        return Account.class;
    }

    @Override
    protected Account newEntity(final long id) {
        return account(id);
    }

    @Override
    protected List<Nested<Account, ?>> nested() {
        return List.of(new Nested<Account, User>(Account::user, this.userReader));
    }

}