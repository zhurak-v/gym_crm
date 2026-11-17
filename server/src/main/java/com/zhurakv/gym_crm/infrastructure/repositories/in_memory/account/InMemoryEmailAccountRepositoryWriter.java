package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.account.EmailAccountRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryEmailAccountRepositoryWriter
        extends InMemoryRepositoryWriter<Long, EmailAccount>
        implements EmailAccountRepositoryWriter {

    public InMemoryEmailAccountRepositoryWriter() {
        super(Long.class, EmailAccount.class);
    }

    @Override
    public EmailAccount save(final EmailAccount entity) {
        final Storage<Long, EmailAccount> emailAccountStorage = this.storage();

        this.requireUnique(emailAccountStorage, entity.id());

        this.cascade(entity);
        return this.put(emailAccountStorage, entity);
    }

    @Override
    public EmailAccount update(final EmailAccount entity) {
        final Storage<Long, EmailAccount> emailAccountStorage = this.storage();

        this.requireExists(emailAccountStorage, entity.id());

        this.cascade(entity);
        return this.put(emailAccountStorage, entity);
    }

    private void cascade(final EmailAccount emailAccount) {
        final Storage<Long, Account> accountStorage = this.storage(Account.class);
        final Storage<Long, User> userStorage = this.storage(User.class);

        final Account account = emailAccount.account();
        final User user = account.user();

        userStorage.put(user.id(), user);
        accountStorage.put(account.id(), account);
    }

}