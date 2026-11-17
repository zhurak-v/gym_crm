package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.models.entities.user.User;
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

        this.requireUnique(oAuthAccountStorage, entity.id());

        this.cascade(entity);
        return this.put(oAuthAccountStorage, entity);
    }

    @Override
    public OAuthAccount update(final OAuthAccount entity) {
        final Storage<Long, OAuthAccount> oAuthAccountStorage = this.storage();

        this.requireExists(oAuthAccountStorage, entity.id());

        this.cascade(entity);
        return this.put(oAuthAccountStorage, entity);
    }

    private void cascade(final OAuthAccount oAuthAccount) {
        final Storage<Long, Account> accountStorage = this.storage(Account.class);
        final Storage<Long, User> userStorage = this.storage(User.class);

        final Account account = oAuthAccount.account();
        final User user = account.user();

        userStorage.put(user.id(), user);
        accountStorage.put(account.id(), account);
    }

}