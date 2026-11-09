package com.zhurakv.gym_crm.core.repositories.account;

import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface OAuthAccountRepositoryReader extends AccountRepositoryReader<OAuthAccount> {

    @NotNull
    Optional<OAuthAccount> findBySubjectAndIssuer(
            @NotNull final String subject,
            @NotNull final String issuer
    );

}