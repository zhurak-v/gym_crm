package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.employee;

class InMemoryEmployeeRepositoryReaderTest extends InMemoryRepositoryReaderContract<Employee> {

    private final InMemoryEmployeeRepositoryReader<Employee> reader =
            new InMemoryEmployeeRepositoryReader<>(Employee.class);
    private final InMemoryEmployeeRepositoryWriter<Employee> writer =
            new InMemoryEmployeeRepositoryWriter<>(Employee.class);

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
    protected void persist(final Employee entity) {
        this.writer.save(entity);
    }

}
