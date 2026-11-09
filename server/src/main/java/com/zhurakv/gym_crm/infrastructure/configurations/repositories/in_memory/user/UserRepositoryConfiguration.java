package com.zhurakv.gym_crm.infrastructure.configurations.repositories.in_memory.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserRepositoryConfiguration {

    public UserRepositoryConfiguration() {}

    @Bean
    public UserRepositoryReader<User> inMemoryUserRepositoryReader() {
        return new InMemoryUserRepositoryReader<>(User.class);
    }

    @Bean
    public UserRepositoryWriter<User> inMemoryUserRepositoryWriter() {
        return new InMemoryUserRepositoryWriter<>(User.class);
    }

}
