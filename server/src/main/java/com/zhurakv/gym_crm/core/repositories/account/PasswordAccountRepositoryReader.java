package com.zhurakv.gym_crm.core.repositories.account;

import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface PasswordAccountRepositoryReader extends AccountRepositoryReader<PasswordAccount> {

    @NotNull
    Optional<PasswordAccount> findByLogin(@NotNull final String login);

}