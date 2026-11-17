package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.account.AccountRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryAccountRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Account>
        implements AccountRepositoryWriter {

    public InMemoryAccountRepositoryWriter() {
        super(Long.class, Account.class);
    }

    @Override
    public Account save(final Account entity) {
        final Storage<Long, Account> accountStorage = this.storage();

        this.requireUnique(accountStorage, entity.id());

        this.cascade(entity);
        return this.put(accountStorage, entity);
    }

    @Override
    public Account update(final Account entity) {
        final Storage<Long, Account> accountStorage = this.storage();

        this.requireExists(accountStorage, entity.id());

        this.cascade(entity);
        return this.put(accountStorage, entity);
    }

    private void cascade(final Account account) {
        final Storage<Long, User> userStorage = this.storage(User.class);
        final User user = account.user();

        userStorage.put(user.id(), user);
    }

}