package cy.ac.ucy.cs.epl425.LMS.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cy.ac.ucy.cs.epl425.LMS.model.Employee;
import cy.ac.ucy.cs.epl425.LMS.service.EmployeeService;

@RestController
@RequestMapping("/api")
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;

    // Retrieves a list of all Employees with optional parameter.
    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getAllEmployees(@RequestParam(required = false) String department) {
        try {
            List<Employee> employees;
            if (department == null) { // If optional parameter is not set, return all employees.
                employees = employeeService.getAllEmployees();
            } else { // If optional parameter is set, return employees in specified department.
                employees = employeeService.getAllEmployeesInDepartment(department);
            }
            if (employees.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT); // If no employees were found return 204 NO CONTENT.
            }
            return new ResponseEntity<>(employees, HttpStatus.OK); // On successful retrieval return 200 OK.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // If there is an error return 500
                                                                                 // SERVER ERROR.
        }
    }

    // Retrieves an Employee by id.
    @GetMapping("/employees/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable("id") Long id) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            if (employee != null) {
                return new ResponseEntity<>(employee, HttpStatus.OK); // On successful retrieval return 200 OK.
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND); // If specified employee is not FOUND return 404 NOT
                                                                   // FOUND.
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // If there is an error return 500
                                                                                 // SERVER ERROR.
        }
    }

    // Creates new Employee.
    @PostMapping("/employees")
    public ResponseEntity<Employee> createNewEmployee(@RequestBody Employee employee) {
        try {
            Employee employee_ = employeeService // Contains created employee.
                    .createEmployee(new Employee(employee.getFirstname(), employee.getLastname(),
                            employee.getDepartment(), employee.getDateOfBirth()));
            return new ResponseEntity<>(employee_, HttpStatus.CREATED); // On success retrurns created Entity with 201
                                                                        // CREATED.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed.
        }
    }

    // Updates an employee by id.
    @PutMapping("/employees/{id}")
    public ResponseEntity<Employee> updateEmployeeById(@PathVariable("id") Long id, @RequestBody Employee employee) {
        try {
            Employee employee_ = employeeService.getEmployeeById(id);

            if (employee_ == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND); // If specified employee to update is not FOUND
                                                                   // return 404 NOT FOUND.
            }

            employee_ = employeeService // Contains updated employee.
                    .updateEmployeeById((new Employee(employee.getFirstname(), employee.getLastname(),
                            employee.getDepartment(), employee.getDateOfBirth())), id);
            return new ResponseEntity<>(employee_, HttpStatus.OK); // On successful update, returns updated Entity with
                                                                   // 200 OK.

        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed returns 500
                                                                                 // SERVER ERROR.
        }
    }

    // Deletes all employees.
    @DeleteMapping("/employees")
    public ResponseEntity<Void> deleteAllEmployees() {
        try {
            employeeService.deleteAllEmployees();
            return new ResponseEntity<>(null, HttpStatus.NO_CONTENT); // If deletion was successul return 204 NO
                                                                      // CONTENT.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed returns 500
                                                                                 // SERVER ERROR.
        }
    }

    // Deletes employee by id.
    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Void> deleteEmployeeById(@PathVariable("id") Long id) {
        try {
            employeeService.deleteEmployeeById(id);
            return new ResponseEntity<>(null, HttpStatus.NO_CONTENT); // If deletion was successul return 204 NO
                                                                      // CONTENT.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed returns 500
                                                                                 // SERVER ERROR.
        }
    }
}
