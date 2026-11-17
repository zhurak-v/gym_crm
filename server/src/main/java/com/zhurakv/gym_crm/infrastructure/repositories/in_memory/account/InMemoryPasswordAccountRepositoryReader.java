package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.repositories.account.PasswordAccountRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InMemoryPasswordAccountRepositoryReader
        extends InMemoryRepositoryReader<Long, PasswordAccount>
        implements PasswordAccountRepositoryReader {

    public InMemoryPasswordAccountRepositoryReader() {
        super(Long.class, PasswordAccount.class);
    }

    @Override
    public Optional<PasswordAccount> findByLogin(final String login) {
        return this.storage().values().stream()
                .filter(a -> a.login().equals(login))
                .findFirst();
    }

}