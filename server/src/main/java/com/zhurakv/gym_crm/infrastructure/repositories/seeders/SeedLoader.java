package com.zhurakv.gym_crm.infrastructure.repositories.seeders;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.json.JsonMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

@Component
public final class SeedLoader {

    private final ResourceLoader resourceLoader;
    private final JsonMapper jsonMapper;
    private final Validator validator;

    @Autowired
    public SeedLoader(
            final ResourceLoader resourceLoader,
            final JsonMapper jsonMapper,
            final Validator validator
    ) {
        this.resourceLoader = resourceLoader;
        this.jsonMapper = jsonMapper;
        this.validator = validator;
    }

    public <T> List<T> loadSeeds(final String path, final Class<T> type) {
        final Resource resource = this.resourceLoader.getResource(path);

        try (final InputStream stream = resource.getInputStream()) {
            final JavaType listType = this.jsonMapper.getTypeFactory()
                    .constructCollectionType(List.class, type);

            final List<T> seeds = this.jsonMapper.readValue(stream, listType);

            seeds.forEach(seed -> {
                final Set<ConstraintViolation<T>> violations = this.validator.validate(seed);

                if (!violations.isEmpty()) {
                    throw new ConstraintViolationException(violations);
                }
            });

            return seeds;

        } catch (final IOException ex) {
            throw new RuntimeException("Failed to load seeds from: " + path, ex);
        }
    }

}
