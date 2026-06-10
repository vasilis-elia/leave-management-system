package cy.ac.ucy.cs.epl425.LMS.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cy.ac.ucy.cs.epl425.LMS.model.Employee;
import cy.ac.ucy.cs.epl425.LMS.repository.EmployeeRepository;

@Service
public class EmployeeService {

    @Autowired
    EmployeeRepository employeeRepository;

    // Retrieves a list of all Employees.
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        this.employeeRepository.findAll().forEach(employees::add);
        return employees;
    }

    // Retrieves a list of all Employees belonging to a department whose name includes the specified one.
    public List<Employee> getAllEmployeesInDepartment(String department) {
        List<Employee> employees = new ArrayList<>();
        this.employeeRepository.findByDepartmentContaining(department).forEach(employees::add);
        return employees;
    }

    // Retrieves an Employee by id.
    public Employee getEmployeeById(Long id) {
        Optional<Employee> employee = this.employeeRepository.findById(id);
        if (employee.isPresent()) {
            return employee.get();
        } else {
            return null;
        }
    }

    // Creates new Employee.
    public Employee createEmployee(Employee employee) {
        return this.employeeRepository.save(employee);
    }

    // Updates an Employee by id.
    public Employee updateEmployeeById(Employee employee, Long id) {
        // Since specified employee will probably not have an id (since it is auto incremented) we need to get the existing one if it exists,
        // update its properties and then use that one to update the DB record.
        Employee existing = this.employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found")); // Throws exception if it does not exist that will handled in the controller.

        existing.setFirstname(employee.getFirstname()); // Updates the existing employee's details.
        existing.setLastname(employee.getLastname());
        existing.setDepartment(employee.getDepartment());
        existing.setDateOfBirth(employee.getDateOfBirth());

        return this.employeeRepository.save(existing); // Updates the Entity and returns the updated Entity.
    }

    // Deletes all Employees.
    public void deleteAllEmployees() {
        this.employeeRepository.deleteAll();
    }

    // Deletes an Employee by id.
    public void deleteEmployeeById(Long id) {
        this.employeeRepository.deleteById(id);
    }
}
