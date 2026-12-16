package com.zhurakv.gym_crm.configurations.generator.id;

import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import com.zhurakv.gym_crm.services.generator.id.impl.BlockingLongIdentifierGenerator;
import com.zhurakv.gym_crm.services.generator.id.impl.JdbcLongIdentifierGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.nio.file.Path;

@Configuration
public class IdentifierGeneratorConfiguration {

    public IdentifierGeneratorConfiguration() {}

    @Bean
    public IdentifierGenerator<Long> blockingLongIdentifierGenerator() {
        return BlockingLongIdentifierGenerator.instance(Path.of("data/generator/id/long/last_id.txt"));
    }

    @Bean
    @Primary
    public IdentifierGenerator<Long> jdbcLongIdentifierGenerator(final DataSource dataSource) {
        return new JdbcLongIdentifierGenerator(dataSource);
    }

}
