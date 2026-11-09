package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.repositories.account.OAuthAccountRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryOAuthAccountRepositoryWriter
        extends InMemoryRepositoryWriter<Long, OAuthAccount>
        implements OAuthAccountRepositoryWriter {

    public InMemoryOAuthAccountRepositoryWriter() {
        super(Long.class, OAuthAccount.class);
    }

    @Override
    public OAuthAccount save(final OAuthAccount entity) {
        final Storage<Long, OAuthAccount> oAuthAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireUnique(oAuthAccountStorage, entity.id());

        this.put(accountStorage, entity);

        return this.put(oAuthAccountStorage, entity);
    }

    @Override
    public OAuthAccount update(final OAuthAccount entity) {
        final Storage<Long, OAuthAccount> oAuthAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireExists(oAuthAccountStorage, entity.id());

        this.put(accountStorage, entity);

        return this.put(oAuthAccountStorage, entity);
    }

    @Override
    public OAuthAccount delete(final Long id) {
        final Storage<Long, OAuthAccount> oAuthAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireExists(oAuthAccountStorage, id);

        accountStorage.remove(id);

        return oAuthAccountStorage.remove(id);
    }

}