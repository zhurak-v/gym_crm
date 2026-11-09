package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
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
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireUnique(passwordAccountStorage, entity.id());

        this.put(accountStorage, entity);

        return this.put(passwordAccountStorage, entity);
    }

    @Override
    public PasswordAccount update(final PasswordAccount entity) {
        final Storage<Long, PasswordAccount> passwordAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireExists(passwordAccountStorage, entity.id());

        this.put(accountStorage, entity);

        return this.put(passwordAccountStorage, entity);
    }

    @Override
    public PasswordAccount delete(final Long id) {
        final Storage<Long, PasswordAccount> passwordAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireExists(passwordAccountStorage, id);

        accountStorage.remove(id);

        return passwordAccountStorage.remove(id);
    }

}