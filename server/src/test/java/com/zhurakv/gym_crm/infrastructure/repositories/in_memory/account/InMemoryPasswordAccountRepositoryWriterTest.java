package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.passwordAccount;

class InMemoryPasswordAccountRepositoryWriterTest extends InMemoryRepositoryWriterContract<PasswordAccount> {

    private final InMemoryPasswordAccountRepositoryWriter writer = new InMemoryPasswordAccountRepositoryWriter();
    private final InMemoryPasswordAccountRepositoryReader reader = new InMemoryPasswordAccountRepositoryReader();

    @Override
    protected RepositoryWriter<Long, PasswordAccount> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, PasswordAccount> reader() {
        return this.reader;
    }

    @Override
    protected Class<PasswordAccount> expectedEntityType() {
        return PasswordAccount.class;
    }

    @Override
    protected PasswordAccount newEntity(final long id) {
        return passwordAccount(id);
    }

    @Override
    protected List<RepositoryReader<Long, ?>> parentReaders() {
        return List.of(new InMemoryAccountRepositoryReader<>(Account.class));
    }

}
