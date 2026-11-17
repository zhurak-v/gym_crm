package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainer;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee.InMemoryEmployeeRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.trainer;

class InMemoryTrainerRepositoryWriterTest extends InMemoryRepositoryWriterContract<Trainer> {

    private final InMemoryTrainerRepositoryWriter writer = new InMemoryTrainerRepositoryWriter();
    private final InMemoryTrainerRepositoryReader reader = new InMemoryTrainerRepositoryReader();
    private final InMemoryEmployeeRepositoryReader employeeReader = new InMemoryEmployeeRepositoryReader();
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
                new Nested<Trainer, Employee>(Trainer::employee, this.employeeReader),
                new Nested<Trainer, User>(t -> t.employee().user(), this.userReader)
        );
    }

}