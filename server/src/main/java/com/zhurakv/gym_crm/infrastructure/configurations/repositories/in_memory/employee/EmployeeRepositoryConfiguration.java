package com.zhurakv.gym_crm.infrastructure.configurations.repositories.in_memory.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryReader;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee.InMemoryEmployeeRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.employee.InMemoryEmployeeRepositoryWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmployeeRepositoryConfiguration {

    public EmployeeRepositoryConfiguration() {}

    @Bean
    public EmployeeRepositoryReader<Employee> inMemoryEmployeeRepositoryReader() {
        return new InMemoryEmployeeRepositoryReader<>(Employee.class);
    }

    @Bean
    public EmployeeRepositoryWriter<Employee> inMemoryEmployeeRepositoryWriter() {
        return new InMemoryEmployeeRepositoryWriter<>(Employee.class);
    }

}
