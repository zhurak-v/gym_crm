package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainer;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryTrainerRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Trainer>
        implements TrainerRepositoryWriter {

    public InMemoryTrainerRepositoryWriter() {
        super(Long.class, Trainer.class);
    }

    @Override
    public Trainer save(final Trainer entity) {
        final Storage<Long, Trainer> trainerStorage = this.storage();

        this.requireUnique(trainerStorage, entity.id());

        this.cascade(entity);
        return this.put(trainerStorage, entity);
    }

    @Override
    public Trainer update(final Trainer entity) {
        final Storage<Long, Trainer> trainerStorage = this.storage();

        this.requireExists(trainerStorage, entity.id());

        this.cascade(entity);
        return this.put(trainerStorage, entity);
    }

    private void cascade(final Trainer trainer) {
        final Storage<Long, Employee> employeeStorage = this.storage(Employee.class);
        final Storage<Long, User> userStorage = this.storage(User.class);

        final Employee employee = trainer.employee();
        final User user = employee.user();

        userStorage.put(user.id(), user);
        employeeStorage.put(employee.id(), employee);
    }

}