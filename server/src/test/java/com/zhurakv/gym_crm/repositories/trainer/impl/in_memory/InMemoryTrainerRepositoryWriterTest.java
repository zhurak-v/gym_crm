package com.zhurakv.gym_crm.repositories.trainer.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.repositories.user.impl.in_memory.InMemoryUserRepositoryReader;

import java.util.List;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.trainer;

class InMemoryTrainerRepositoryWriterTest extends InMemoryRepositoryWriterContract<Trainer> {

    private final InMemoryTrainerRepositoryWriter writer = new InMemoryTrainerRepositoryWriter();
    private final InMemoryTrainerRepositoryReader reader = new InMemoryTrainerRepositoryReader();
    private final InMemoryUserRepositoryReader userReader = new InMemoryUserRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Trainer> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Trainer> reader() {
        return this.reader;
    }

    @Override
    protected Class<Trainer> expectedEntityType() {
        return Trainer.class;
    }

    @Override
    protected Trainer newEntity(final long id) {
        return trainer(id);
    }

    @Override
    protected List<Nested<Trainer, ?>> nested() {
        return List.of(
                new Nested<Trainer, User>(Trainer::user, this.userReader)
        );
    }

}