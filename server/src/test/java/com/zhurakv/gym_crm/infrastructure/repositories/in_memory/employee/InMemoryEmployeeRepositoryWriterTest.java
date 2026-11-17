package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.employee;

class InMemoryEmployeeRepositoryWriterTest extends InMemoryRepositoryWriterContract<Employee> {

    private final InMemoryEmployeeRepositoryWriter writer = new InMemoryEmployeeRepositoryWriter();
    private final InMemoryEmployeeRepositoryReader reader = new InMemoryEmployeeRepositoryReader();
    private final InMemoryUserRepositoryReader userReader = new InMemoryUserRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Employee> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Employee> reader() {
        return this.reader;
    }

    @Override
    protected Class<Employee> expectedEntityType() {
        return Employee.class;
    }

    @Override
    protected Employee newEntity(final long id) {
        return employee(id);
    }

    @Override
    protected List<Nested<Employee, ?>> nested() {
        return List.of(new Nested<Employee, User>(Employee::user, this.userReader));
    }

}