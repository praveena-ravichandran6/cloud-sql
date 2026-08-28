package com.transunion.cloud_sql.service;

import com.transunion.cloud_sql.entity.Employee;
import com.transunion.cloud_sql.exception.DatabaseException;
import com.transunion.cloud_sql.repository.EmployeeRepositoryImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepositoryImpl employeeRepository;

    public EmployeeServiceImpl(EmployeeRepositoryImpl employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        try {
            log.info("Saving employee: {}", employee.getEmail());
            return employeeRepository.save(employee);
        } catch (DatabaseException e) {
            log.error("Failed to save employee: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public List<Employee> getAllEmployees() {
        try {
            log.info("Fetching all employees");
            return employeeRepository.findAll();
        } catch (DatabaseException e) {
            log.error("Failed to fetch all employees: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Employee getEmployeeById(Long id) {
        try {
            log.info("Fetching employee by id: {}", id);
            return employeeRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Employee not found with id: {}", id);
                        return new RuntimeException("Employee not found with id: " + id);
                    });
        } catch (DatabaseException e) {
            log.error("Failed to fetch employee by id: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Employee updateEmployee(Long id, Employee employee) {
        try {
            log.info("Updating employee with id: {}", id);
            Employee existingEmployee = employeeRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Employee not found for update with id: {}", id);
                        return new RuntimeException("Employee not found");
                    });

            existingEmployee.setName(employee.getName());
            existingEmployee.setEmail(employee.getEmail());

            return employeeRepository.save(existingEmployee);
        } catch (DatabaseException e) {
            log.error("Failed to update employee: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public void deleteEmployee(Long id) {
        try {
            log.info("Deleting employee with id: {}", id);
            Employee employee = employeeRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Employee not found for deletion with id: {}", id);
                        return new RuntimeException("Employee not found");
                    });

            employeeRepository.delete(employee);
        } catch (DatabaseException e) {
            log.error("Failed to delete employee: {}", e.getMessage());
            throw e;
        }
    }
}
