package com.zhurakv.gym_crm.core.repositories.employee;

import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.repositories.user.UserRepositoryWriter;

public interface EmployeeRepositoryWriter<E extends Employee> extends UserRepositoryWriter<E> {
}
