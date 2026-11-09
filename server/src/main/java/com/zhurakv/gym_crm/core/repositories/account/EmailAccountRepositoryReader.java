package com.zhurakv.gym_crm.core.repositories.account;

import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface EmailAccountRepositoryReader extends AccountRepositoryReader<EmailAccount> {

    @NotNull
    Optional<EmailAccount> findByEmail(@NotNull final String email);

}
