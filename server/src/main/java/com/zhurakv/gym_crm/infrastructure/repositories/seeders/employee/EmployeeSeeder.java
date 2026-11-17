package com.zhurakv.gym_crm.infrastructure.repositories.seeders.employee;

import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(7)
@Component
public final class EmployeeSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/employee/employees.json";

    private final SeedLoader seedLoader;
    private final EmployeeMapper employeeMapper;
    private final EmployeeRepositoryWriter employeeRepositoryWriter;

    @Autowired
    public EmployeeSeeder(
            final SeedLoader seedLoader,
            final EmployeeMapper employeeMapper,
            final EmployeeRepositoryWriter employeeRepositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.employeeMapper = employeeMapper;
        this.employeeRepositoryWriter = employeeRepositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, EmployeeSeed.class)
                .stream()
                .map(this.employeeMapper::map)
                .forEach(this.employeeRepositoryWriter::save);
    }

}
