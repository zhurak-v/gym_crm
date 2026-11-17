package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.repositories.account.EmailAccountRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InMemoryEmailAccountRepositoryReader
        extends InMemoryRepositoryReader<Long, EmailAccount>
        implements EmailAccountRepositoryReader {

    public InMemoryEmailAccountRepositoryReader() {
        super(Long.class, EmailAccount.class);
    }

    @Override
    public Optional<EmailAccount> findByEmail(final String email) {
        return this.storage().values().stream()
                .filter(a -> a.email().equals(email))
                .findFirst();
    }

}