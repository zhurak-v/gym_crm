package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.repositories.account.OAuthAccountRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InMemoryOAuthAccountRepositoryReader
        extends InMemoryRepositoryReader<Long, OAuthAccount>
        implements OAuthAccountRepositoryReader {

    public InMemoryOAuthAccountRepositoryReader() {
        super(Long.class, OAuthAccount.class);
    }

    @Override
    public Optional<OAuthAccount> findBySubjectAndIssuer(
            final String subject,
            final String issuer
    ) {
        return this.storage().values().stream()
                .filter(a -> a.subject().equals(subject))
                .filter(a -> a.issuer().equals(issuer))
                .findFirst();
    }

}