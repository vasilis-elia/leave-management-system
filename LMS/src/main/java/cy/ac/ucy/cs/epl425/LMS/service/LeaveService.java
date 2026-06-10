package cy.ac.ucy.cs.epl425.LMS.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cy.ac.ucy.cs.epl425.LMS.model.Leave;
import cy.ac.ucy.cs.epl425.LMS.repository.EmployeeRepository;
import cy.ac.ucy.cs.epl425.LMS.repository.LeaveRepository;

@Service
public class LeaveService {

    @Autowired
    LeaveRepository leaveRepository;
    @Autowired
    EmployeeRepository employeeRepository;

    // Retrieves a list of Leaves based on start date, end date and approved in case
    // they are set.
    public List<Leave> getLeaves(LocalDate startDate, LocalDate endDate, Boolean approved) {
        List<Leave> leaves = new ArrayList<>();

        if (startDate != null && endDate != null && approved != null) {
            this.leaveRepository
                    .findByStartDateGreaterThanEqualAndEndDateLessThanEqualAndApproved(startDate, endDate, approved)
                    .forEach(leaves::add);
            return leaves;
        } else if (startDate != null && endDate != null) {
            this.leaveRepository.findByStartDateGreaterThanEqualAndEndDateLessThanEqual(startDate, endDate)
                    .forEach(leaves::add);
            return leaves;
        } else if (startDate != null && approved != null) {
            this.leaveRepository.findByStartDateGreaterThanEqualAndApproved(startDate, approved).forEach((leaves::add));
            return leaves;
        } else if (endDate != null && approved != null) {
            this.leaveRepository.findByEndDateLessThanEqualAndApproved(endDate, approved).forEach((leaves::add));
            return leaves;
        } else if (startDate != null) {
            this.leaveRepository.findByStartDateGreaterThanEqual(startDate).forEach(leaves::add);
            return leaves;
        } else if (endDate != null) {
            this.leaveRepository.findByEndDateLessThanEqual(endDate).forEach(leaves::add);
            return leaves;
        } else if (approved != null) {
            this.leaveRepository.findByApproved(approved).forEach(leaves::add);
            return leaves;
        } else {
            this.leaveRepository.findAll().forEach(leaves::add); // When no parameters are set returns all Leaves.
            return leaves;
        }
    }

    // Retrieves a leave by id.
    public Leave getLeaveById(Long id) {
        Optional<Leave> leave = this.leaveRepository.findById(id);
        if (leave.isPresent()) {
            return leave.get();
        } else {
            return null;
        }
    }

    // Creates new leave. Leave should have the employee id set.
    public Leave createLeaveByEmployeeId(Leave leave, Long employeeId) {
        // If the employee with specified id does not exist then the leave cannot be
        // created.
        if (!this.employeeRepository.existsById(employeeId)) {
            throw new RuntimeException("No employee exists for specified employee id");
        }

        leave.setEmployeeId(employeeId); // Makes sure the employee id is to the leave.

        return this.leaveRepository.save(leave);
    }

    // Updates the leave by id.
    public Leave updateLeaveById(Leave leave, Long id) {
        // Since specified leave will probably not have an id (since it is auto
        // incremented) we need to get the existing one if it exists,
        // update its properties and then use that one to update the DB record.
        Leave existing = this.leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found")); // Throws exception if it does not exist
                                                                             // that will handled in the controller.

        existing.setEmployeeId(leave.getEmployeeId());
        existing.setDescription(leave.getDescription());
        existing.setStartDate(leave.getStartDate());
        existing.setEndDate(leave.getEndDate());
        existing.setApproved(leave.getApproved());

        return this.leaveRepository.save(existing); // Updates the Entity.
    }

    // Deletes all leaves.
    public void deleteAllLeaves() {
        this.leaveRepository.deleteAll();
    }

    // Deletes leave by id.
    public void deleteLeaveById(Long id) {
        this.leaveRepository.deleteById(id);
    }
}
