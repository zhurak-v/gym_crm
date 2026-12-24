package com.zhurakv.gym_crm.repositories.impl.seeders;

import com.zhurakv.gym_crm.models.entities.Entity;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.repositories.impl.seeders.trainee.TraineeMapper;
import com.zhurakv.gym_crm.repositories.impl.seeders.trainee.TraineeSeed;
import com.zhurakv.gym_crm.repositories.impl.seeders.trainer.TrainerMapper;
import com.zhurakv.gym_crm.repositories.impl.seeders.trainer.TrainerSeed;
import com.zhurakv.gym_crm.repositories.impl.seeders.training.TrainingMapper;
import com.zhurakv.gym_crm.repositories.impl.seeders.training.TrainingSeed;
import com.zhurakv.gym_crm.repositories.impl.seeders.user.UserMapper;
import com.zhurakv.gym_crm.repositories.impl.seeders.user.UserSeed;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.DefaultResourceLoader;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class SeedRecordStateTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void seedFilesAndMappersPreserveRecordState() throws IOException {
        final SeedLoader loader = this.context.getBean(SeedLoader.class);
        final JsonMapper jsonMapper = this.context.getBean(JsonMapper.class);
        final Validator validator = this.context.getBean(Validator.class);

        this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/user/users.json",
                UserSeed.class, this.context.getBean(UserMapper.class)::map);
        this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/trainee/trainees.json",
                TraineeSeed.class, this.context.getBean(TraineeMapper.class)::map);
        this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/trainer/trainers.json",
                TrainerSeed.class, this.context.getBean(TrainerMapper.class)::map);
        this.checkSeeds(loader, jsonMapper, validator, "classpath:seed/training/trainings.json",
                TrainingSeed.class, this.context.getBean(TrainingMapper.class)::map);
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
            assertThrows(JacksonException.class, () -> jsonMapper.treeToValue(json, seedType));
        }
    }
}
