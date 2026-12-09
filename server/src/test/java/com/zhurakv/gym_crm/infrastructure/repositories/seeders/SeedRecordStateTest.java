package com.zhurakv.gym_crm.infrastructure.repositories.seeders;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import com.zhurakv.gym_crm.infrastructure.configurations.application.ApplicationConfiguration;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainee.TraineeMapper;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainee.TraineeSeed;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainer.TrainerMapper;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainer.TrainerSeed;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.training.TrainingMapper;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.training.TrainingSeed;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.user.UserMapper;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.user.UserSeed;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.io.DefaultResourceLoader;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SeedRecordStateTest {

    @Test
    void seedFilesAndMappersPreserveRecordState() throws IOException {
        try (final var context = new AnnotationConfigApplicationContext(ApplicationConfiguration.class)) {
            final SeedLoader loader = context.getBean(SeedLoader.class);
            final JsonMapper jsonMapper = context.getBean(JsonMapper.class);
            final Validator validator = context.getBean(Validator.class);

            this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/user/users.json",
                    UserSeed.class, context.getBean(UserMapper.class)::map);
            this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/trainee/trainees.json",
                    TraineeSeed.class, context.getBean(TraineeMapper.class)::map);
            this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/trainer/trainers.json",
                    TrainerSeed.class, context.getBean(TrainerMapper.class)::map);
            this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/training/trainings.json",
                    TrainingSeed.class, context.getBean(TrainingMapper.class)::map);
        }
    }

    private <T> void checkSeeds(
            final SeedLoader loader,
            final JsonMapper jsonMapper,
            final Validator validator,
            final String path,
            final Class<T> seedType,
            final Function<T, ? extends Entity<?>> mapper
    ) throws IOException {
        final List<T> seeds = loader.loadSeeds(path, seedType);
        assertFalse(seeds.isEmpty());

        final ObjectNode[] entries;
        try (final InputStream stream = new DefaultResourceLoader().getResource(path).getInputStream()) {
            entries = jsonMapper.readValue(stream, ObjectNode[].class);
        }
        assertEquals(seeds.size(), entries.length);

        for (int i = 0; i < seeds.size(); i++) {
            final T seed = seeds.get(i);
            assertEquals(RecordState.ACTIVE, mapper.apply(seed).state());

            final ObjectNode json = entries[i];
            json.put("state", "ARCHIVED");
            final T archived = jsonMapper.treeToValue(json, seedType);
            assertEquals(RecordState.ARCHIVED, mapper.apply(archived).state());

            json.remove("state");
            assertFalse(validator.validate(jsonMapper.treeToValue(json, seedType)).isEmpty());
            json.putNull("state");
            assertFalse(validator.validate(jsonMapper.treeToValue(json, seedType)).isEmpty());
            json.put("state", "INVALID");
            assertThrows(JsonProcessingException.class, () -> jsonMapper.treeToValue(json, seedType));
        }
    }
}
