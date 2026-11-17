package com.zhurakv.gym_crm.infrastructure.configurations.repositories.in_memory.abonement;

import com.zhurakv.gym_crm.core.models.entities.abonement.Abonement;
import com.zhurakv.gym_crm.core.repositories.abonement.AbonementRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.abonement.InMemoryAbonementRepositoryReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AbonementRepositoryConfiguration {

    public AbonementRepositoryConfiguration() {}

    @Bean
    public AbonementRepositoryReader<Abonement> inMemoryAbonementRepositoryReader() {
        return new InMemoryAbonementRepositoryReader<>(Abonement.class);
    }

}
