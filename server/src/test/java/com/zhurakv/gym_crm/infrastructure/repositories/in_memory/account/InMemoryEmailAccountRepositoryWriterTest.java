package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.emailAccount;

class InMemoryEmailAccountRepositoryWriterTest extends InMemoryRepositoryWriterContract<EmailAccount> {

    private final InMemoryEmailAccountRepositoryWriter writer = new InMemoryEmailAccountRepositoryWriter();
    private final InMemoryEmailAccountRepositoryReader reader = new InMemoryEmailAccountRepositoryReader();
    private final InMemoryAccountRepositoryReader accountReader = new InMemoryAccountRepositoryReader();
    private final InMemoryUserRepositoryReader userReader = new InMemoryUserRepositoryReader();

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
    protected List<Nested<EmailAccount, ?>> nested() {
        return List.of(
                new Nested<EmailAccount, Account>(EmailAccount::account, this.accountReader),
                new Nested<EmailAccount, User>(a -> a.account().user(), this.userReader)
        );
    }

}