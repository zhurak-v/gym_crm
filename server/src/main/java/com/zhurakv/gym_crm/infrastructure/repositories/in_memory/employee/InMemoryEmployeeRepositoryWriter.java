package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryEmployeeRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Employee>
        implements EmployeeRepositoryWriter {

    public InMemoryEmployeeRepositoryWriter() {
        super(Long.class, Employee.class);
    }

    @Override
    public Employee save(final Employee entity) {
        final Storage<Long, Employee> employeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireUnique(employeeStorage, entity.id());

        userStorage.put(entity.user().id(), entity.user());
        return this.put(employeeStorage, entity);
    }

    @Override
    public Employee update(final Employee entity) {
        final Storage<Long, Employee> employeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireExists(employeeStorage, entity.id());

        userStorage.put(entity.user().id(), entity.user());
        return this.put(employeeStorage, entity);
    }

}
