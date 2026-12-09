package com.zhurakv.gym_crm.infrastructure.configurations.generator.id;

import com.zhurakv.gym_crm.core.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.infrastructure.services.generator.BlockingLongIdentifierGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

@Configuration
public class IdentifierGeneratorConfiguration {

    public IdentifierGeneratorConfiguration() {}

    @Bean
    public IdentifierGenerator<Long> blockingLongIdentifierGenerator() {
        return BlockingLongIdentifierGenerator.instance(Path.of("data/generator/id/long/last_id.txt"));
    }

}
