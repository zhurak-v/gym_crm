package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.repositories.account.EmailAccountRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;

public class InMemoryEmailAccountRepositoryWriter
        extends InMemoryRepositoryWriter<Long, EmailAccount>
        implements EmailAccountRepositoryWriter {

    public InMemoryEmailAccountRepositoryWriter() {
        super(Long.class, EmailAccount.class);
    }

    @Override
    public EmailAccount save(final EmailAccount entity) {
        final Storage<Long, EmailAccount> emailAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireUnique(emailAccountStorage, entity.id());

        this.put(accountStorage, entity);

        return this.put(emailAccountStorage, entity);
    }

    @Override
    public EmailAccount update(final EmailAccount entity) {
        final Storage<Long, EmailAccount> emailAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireExists(emailAccountStorage, entity.id());

        this.put(accountStorage, entity);

        return this.put(emailAccountStorage, entity);
    }

    @Override
    public EmailAccount delete(final Long id) {
        final Storage<Long, EmailAccount> emailAccountStorage = this.storage();
        final Storage<Long, Account> accountStorage = this.storage(Account.class);

        this.requireExists(emailAccountStorage, id);

        accountStorage.remove(id);

        return emailAccountStorage.remove(id);
    }

}
