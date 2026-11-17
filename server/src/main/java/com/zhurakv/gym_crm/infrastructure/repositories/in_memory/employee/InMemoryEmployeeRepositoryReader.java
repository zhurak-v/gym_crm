package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

@Service
public class InMemoryEmployeeRepositoryReader
        extends InMemoryRepositoryReader<Long, Employee>
        implements EmployeeRepositoryReader {

    public InMemoryEmployeeRepositoryReader() {
        super(Long.class, Employee.class);
    }

}