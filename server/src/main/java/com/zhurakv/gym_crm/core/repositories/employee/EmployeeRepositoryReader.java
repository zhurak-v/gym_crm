package com.zhurakv.gym_crm.core.repositories.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryReader;

public interface EmployeeRepositoryReader<E extends Employee> extends UserRepositoryReader<E> {
}
