package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.account.PasswordAccountRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryPasswordAccountRepositoryWriter
        extends InMemoryRepositoryWriter<Long, PasswordAccount>
        implements PasswordAccountRepositoryWriter {

    public InMemoryPasswordAccountRepositoryWriter() {
        super(Long.class, PasswordAccount.class);
    }

    @Override
    public PasswordAccount save(final PasswordAccount entity) {
        final Storage<Long, PasswordAccount> passwordAccountStorage = this.storage();

        this.requireUnique(passwordAccountStorage, entity.id());

        this.cascade(entity);
        return this.put(passwordAccountStorage, entity);
    }

    @Override
    public PasswordAccount update(final PasswordAccount entity) {
        final Storage<Long, PasswordAccount> passwordAccountStorage = this.storage();

        this.requireExists(passwordAccountStorage, entity.id());

        this.cascade(entity);
        return this.put(passwordAccountStorage, entity);
    }

    private void cascade(final PasswordAccount passwordAccount) {
        final Storage<Long, Account> accountStorage = this.storage(Account.class);
        final Storage<Long, User> userStorage = this.storage(User.class);

        final Account account = passwordAccount.account();
        final User user = account.user();

        userStorage.put(user.id(), user);
        accountStorage.put(account.id(), account);
    }

}