package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.emailAccount;

class InMemoryEmailAccountRepositoryWriterTest extends InMemoryRepositoryWriterContract<EmailAccount> {

    private final InMemoryEmailAccountRepositoryWriter writer = new InMemoryEmailAccountRepositoryWriter();
    private final InMemoryEmailAccountRepositoryReader reader = new InMemoryEmailAccountRepositoryReader();

    @Override
    protected RepositoryWriter<Long, EmailAccount> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, EmailAccount> reader() {
        return this.reader;
    }

    @Override
    protected Class<EmailAccount> expectedEntityType() {
        return EmailAccount.class;
    }

    @Override
    protected EmailAccount newEntity(final long id) {
        return emailAccount(id);
    }

    @Override
    protected List<RepositoryReader<Long, ?>> parentReaders() {
        return List.of(new InMemoryAccountRepositoryReader<>(Account.class));
    }

}
