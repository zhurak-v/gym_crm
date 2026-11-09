package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;

public class InMemoryEmployeeRepositoryReader<E extends Employee>
        extends InMemoryUserRepositoryReader<E>
        implements EmployeeRepositoryReader<E> {

    public InMemoryEmployeeRepositoryReader(final Class<E> entityClass) {
        super(entityClass);
    }

}
