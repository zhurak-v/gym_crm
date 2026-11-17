package com.zhurakv.gym_crm.infrastructure.configurations.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zhurakv.gym_crm.core.models.money.Money;
import com.zhurakv.gym_crm.core.models.period.Period;
import com.zhurakv.gym_crm.core.models.salary.Salary;
import com.zhurakv.gym_crm.infrastructure.configurations.jackson.mixins.MoneyMixin;
import com.zhurakv.gym_crm.infrastructure.configurations.jackson.mixins.PeriodMixin;
import com.zhurakv.gym_crm.infrastructure.configurations.jackson.mixins.SalaryMixin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfiguration {

    public JacksonConfiguration() {}

    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())

                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
                .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                .enable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)

                .addMixIn(Money.class, MoneyMixin.class)
                .addMixIn(Period.class, PeriodMixin.class)
                .addMixIn(Salary.class, SalaryMixin.class)

                .build();
    }

}
