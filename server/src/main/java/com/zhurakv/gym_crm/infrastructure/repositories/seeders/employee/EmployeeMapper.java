package com.zhurakv.gym_crm.infrastructure.repositories.seeders.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class EmployeeMapper implements Mapper<EmployeeSeed, Employee> {

    private final UserRepositoryReader userRepositoryReader;

    @Autowired
    public EmployeeMapper(
            final UserRepositoryReader userRepositoryReader
    ) {
        this.userRepositoryReader = userRepositoryReader;
    }

    @Override
    public Employee map(final EmployeeSeed seed) {
        return new Employee(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                this.fetchUser(seed),
                seed.workPeriods(),
                seed.salary()
        );
    }

    private User fetchUser(final EmployeeSeed seed) {
        return this.userRepositoryReader.find(seed.userId())
                .orElseThrow(() -> new NotFoundException("User with id " + seed.userId() + " not found"));
    }

}
