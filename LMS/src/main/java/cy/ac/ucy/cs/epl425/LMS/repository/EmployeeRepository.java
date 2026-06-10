package cy.ac.ucy.cs.epl425.LMS.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import cy.ac.ucy.cs.epl425.LMS.model.Employee;

@Repository
public interface EmployeeRepository extends CrudRepository<Employee, Long> {
    List<Employee> findByDepartmentContaining(String department); // List of employees in departments whose names
                                                                  // contain the specified string.
}