package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.trainer;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee.InMemoryEmployeeRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryTrainerRepositoryWriter
        extends InMemoryEmployeeRepositoryWriter<Trainer>
        implements TrainerRepositoryWriter {

    public InMemoryTrainerRepositoryWriter() {
        super(Trainer.class);
    }

    @Override
    public Trainer save(final Trainer entity) {
        final Storage<Long, Trainer> trainerStorage = this.storage();
        final Storage<Long, Employee> employeeStorage = this.storage(Employee.class);
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireUnique(trainerStorage, entity.id());

        this.put(employeeStorage, entity);
        this.put(userStorage, entity);

        return this.put(trainerStorage, entity);
    }


    @Override
    public Trainer update(final Trainer entity) {
        final Storage<Long, Trainer> trainerStorage = this.storage();
        final Storage<Long, Employee> employeeStorage = this.storage(Employee.class);
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireExists(trainerStorage, entity.id());

        this.put(employeeStorage, entity);
        this.put(userStorage, entity);

        return this.put(trainerStorage, entity);
    }

    @Override
    public Trainer delete(final Long id) {
        final Storage<Long, Trainer> trainerStorage = this.storage();
        final Storage<Long, Employee> employeeStorage = this.storage(Employee.class);
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireExists(trainerStorage, id);

        userStorage.remove(id);
        employeeStorage.remove(id);
        return trainerStorage.remove(id);
    }

}
