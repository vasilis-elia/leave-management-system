package cy.ac.ucy.cs.epl425.LMS.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.repository.CrudRepository;

import cy.ac.ucy.cs.epl425.LMS.model.Leave;

public interface LeaveRepository extends CrudRepository<Leave, Long> {
    List<Leave> findByStartDateGreaterThanEqual(LocalDate date); // Returns Leaves that were added for the specific date or later.
    List<Leave> findByEndDateLessThanEqual(LocalDate date);      // Returns Leaves that end before the specified date.
    List<Leave> findByApproved(Boolean approved);           // Returns Leaves based on approval.
    List<Leave> findByStartDateGreaterThanEqualAndEndDateLessThanEqual(LocalDate startDate, LocalDate endDate); // Returns Leaves between specified dates.
    List<Leave> findByStartDateGreaterThanEqualAndApproved(LocalDate startDate, Boolean approved); // Returns Leaves added after start date and based on approval.
    List<Leave> findByEndDateLessThanEqualAndApproved(LocalDate endDate, Boolean approved);        // Returns Leaves added before end date and based on approval.
    List<Leave> findByStartDateGreaterThanEqualAndEndDateLessThanEqualAndApproved(LocalDate startDate, LocalDate endDate, Boolean approved); // Returns Leaves between dates and based on approval.
}   