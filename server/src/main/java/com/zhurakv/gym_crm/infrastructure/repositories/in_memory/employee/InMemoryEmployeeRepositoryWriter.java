package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryWriter;

public class InMemoryEmployeeRepositoryWriter<E extends Employee>
        extends InMemoryUserRepositoryWriter<E>
        implements EmployeeRepositoryWriter<E> {

    public InMemoryEmployeeRepositoryWriter(final Class<E> entityClass) {
        super(entityClass);
    }

    @Override
    public E save(final E entity) {
        final Storage<Long, E> employeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireUnique(employeeStorage, entity.id());

        this.put(userStorage, entity);
        return this.put(employeeStorage, entity);
    }

    @Override
    public E update(final E entity) {
        final Storage<Long, E> employeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireExists(employeeStorage, entity.id());

        this.put(userStorage, entity);
        return this.put(employeeStorage, entity);
    }

    @Override
    public E delete(final Long id) {
        final Storage<Long, E> employeeStorage = this.storage();
        final Storage<Long, User> userStorage = this.storage(User.class);

        this.requireExists(employeeStorage, id);

        userStorage.remove(id);
        return employeeStorage.remove(id);
    }

}
