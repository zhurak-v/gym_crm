package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.repositories.account.EmailAccountRepositoryReader;
import java.util.Optional;

public class InMemoryEmailAccountRepositoryReader
        extends InMemoryAccountRepositoryReader<EmailAccount>
        implements EmailAccountRepositoryReader {

    public InMemoryEmailAccountRepositoryReader() {
        super(EmailAccount.class);
    }

    @Override
    public Optional<EmailAccount> findByEmail(final String email) {
        return this.findByProviderId(email);
    }
}
