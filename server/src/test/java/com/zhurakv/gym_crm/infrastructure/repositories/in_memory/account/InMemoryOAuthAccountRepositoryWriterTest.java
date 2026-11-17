package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.oAuthAccount;

class InMemoryOAuthAccountRepositoryWriterTest extends InMemoryRepositoryWriterContract<OAuthAccount> {

    private final InMemoryOAuthAccountRepositoryWriter writer = new InMemoryOAuthAccountRepositoryWriter();
    private final InMemoryOAuthAccountRepositoryReader reader = new InMemoryOAuthAccountRepositoryReader();
    private final InMemoryAccountRepositoryReader accountReader = new InMemoryAccountRepositoryReader();
    private final InMemoryUserRepositoryReader userReader = new InMemoryUserRepositoryReader();

    @Override
    protected RepositoryWriter<Long, OAuthAccount> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, OAuthAccount> reader() {
        return this.reader;
    }

    @Override
    protected Class<OAuthAccount> expectedEntityType() {
        return OAuthAccount.class;
    }

    @Override
    protected OAuthAccount newEntity(final long id) {
        return oAuthAccount(id);
    }

    @Override
    protected List<Nested<OAuthAccount, ?>> nested() {
        return List.of(
                new Nested<OAuthAccount, Account>(OAuthAccount::account, this.accountReader),
                new Nested<OAuthAccount, User>(a -> a.account().user(), this.userReader)
        );
    }

}