package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainer;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.core.repositories.employee.EmployeeRepositoryReader;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class TrainerMapper implements Mapper<TrainerSeed, Trainer> {

    private final EmployeeRepositoryReader employeeRepositoryReader;

    @Autowired
    public TrainerMapper(final EmployeeRepositoryReader employeeRepositoryReader) {
        this.employeeRepositoryReader = employeeRepositoryReader;
    }

    @Override
    public Trainer map(final TrainerSeed seed) {
        return new Trainer(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                this.fetchEmployee(seed),
                seed.specializations(),
                seed.audiences(),
                seed.hourlyRate()
        );
    }

    private Employee fetchEmployee(final TrainerSeed seed) {
        return this.employeeRepositoryReader.find(seed.employeeId())
                .orElseThrow(() -> new NotFoundException("Employee with id " + seed.employeeId() + " not found"));
    }

}
