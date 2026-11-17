package com.zhurakv.gym_crm.core.repositories.account;

import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface PasswordAccountRepositoryReader extends RepositoryReader<Long, PasswordAccount> {

    @NotNull
    Optional<PasswordAccount> findByLogin(@NotNull final String login);

}