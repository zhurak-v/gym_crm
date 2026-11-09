package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.repositories.account.PasswordAccountRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InMemoryPasswordAccountRepositoryReader
        extends InMemoryAccountRepositoryReader<PasswordAccount>
        implements PasswordAccountRepositoryReader {

    public InMemoryPasswordAccountRepositoryReader() {
        super(PasswordAccount.class);
    }

    @Override
    public Optional<PasswordAccount> findByLogin(final String login) {
        return this.findByProviderId(login);
    }
}