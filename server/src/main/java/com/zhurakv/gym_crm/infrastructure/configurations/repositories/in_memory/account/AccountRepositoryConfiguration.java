package com.zhurakv.gym_crm.infrastructure.configurations.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.repositories.account.AccountRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account.InMemoryAccountRepositoryReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountRepositoryConfiguration {

    public AccountRepositoryConfiguration() {}

    @Bean
    public AccountRepositoryReader<Account> inMemoryAccountRepositoryReader() {
        return new InMemoryAccountRepositoryReader<>(Account.class);
    }

}
