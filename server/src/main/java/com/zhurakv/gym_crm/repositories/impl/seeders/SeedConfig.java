package com.zhurakv.gym_crm.repositories.impl.seeders;

import com.fasterxml.jackson.databind.json.JsonMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.beans.factory.config.YamlMapFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;

import java.util.Map;
import java.util.Set;

@Configuration
public class SeedConfig {

    private static final String CONFIG_PATH = "application.yml";
    private static final String ENABLED_KEY = "app.seed.enabled";

    @Bean
    public SeedProperties seedProperties(
            final JsonMapper jsonMapper,
            final Validator validator,
            final Environment environment
    ) {
        final YamlMapFactoryBean factory = new YamlMapFactoryBean();
        factory.setResources(new ClassPathResource(CONFIG_PATH));

        final Map<String, Object> root = factory.getObject();
        final Object app = root == null ? null : root.get("app");
        final Object seed = app instanceof Map<?, ?> map ? map.get("seed") : null;

        final SeedProperties fromYaml = jsonMapper.convertValue(
                seed == null ? Map.of() : seed,
                SeedProperties.class
        );

        final Boolean override = environment.getProperty(ENABLED_KEY, Boolean.class);

        final SeedProperties properties = new SeedProperties(
                override != null ? override : fromYaml.enabled(),
                fromYaml.steps()
        );

        final Set<ConstraintViolation<SeedProperties>> violations = validator.validate(properties);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        return properties;
    }
}