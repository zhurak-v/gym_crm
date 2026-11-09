package com.zhurakv.gym_crm.core.repositories.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Optional;

public interface AccountRepositoryReader<A extends Account> extends RepositoryReader<Long, A> {

    @NotNull
    Optional<A> findByProviderId(@NotNull final String providerId);

    @NotNull
    List<Account> findAccountsByUser(@NotNull final Long userId);

}
