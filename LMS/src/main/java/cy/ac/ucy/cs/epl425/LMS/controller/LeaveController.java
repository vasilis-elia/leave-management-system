package cy.ac.ucy.cs.epl425.LMS.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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

import cy.ac.ucy.cs.epl425.LMS.model.Leave;
import cy.ac.ucy.cs.epl425.LMS.service.LeaveService;

@RestController
@RequestMapping("/api")
public class LeaveController {

    @Autowired
    LeaveService leaveService;

    // Retrieves all Leaves based on optional parameters.
    @GetMapping("/leaves")
    public ResponseEntity<List<Leave>> getLeaves(
            // Date requests need to come with specific format.
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) Boolean approved) {
        try {
            List<Leave> leaves = leaveService.getLeaves(startDate, endDate, approved); // Null parameters are managed in
                                                                                       // Service.

            if (leaves.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT); // In case no leaves were found return 204 NO
                                                                    // CONTENT.
            }
            return new ResponseEntity<>(leaves, HttpStatus.OK); // If retrieval is successful return 200 OK.
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed returns 500
                                                                           // SERVER ERROR.
        }
    }

    // Retrieves Leave by id.
    @GetMapping("/leaves/{id}")
    public ResponseEntity<Leave> getLeaveById(@PathVariable("id") Long id) {
        try {
            Leave leave = leaveService.getLeaveById(id);

            if (leave != null) {
                return new ResponseEntity<>(leave, HttpStatus.OK); // If retrieval is successful return Entity with 200
                                                                   // OK.
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND); // If Entity not found return 404 NOT FOUND.
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // If there is an error return 500
                                                                                 // SERVER ERROR.

        }
    }

    // Creates leave by employee id.
    @PostMapping("/leaves/employees/{eid}")
    public ResponseEntity<Leave> createLeaveById(@PathVariable("eid") Long eid, @RequestBody Leave leave) {
        try {
            if (!Objects.equals(eid, leave.getEmployeeId())) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST); // The leave employee id needs to match the
                                                                           // employee id of the specific pathway.
            }

            Leave leave_ = leaveService // Contains created Leave entity if successful.
                    .createLeaveByEmployeeId(
                            new Leave(leave.getEmployeeId(), leave.getDescription(), leave.getStartDate(),
                                    leave.getEndDate(), leave.getApproved()), eid);

            return new ResponseEntity<>(leave_, HttpStatus.CREATED); // If creation was successful return 201 CREATED.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // If there is an error return 500
                                                                                 // SERVER ERROR.
        }
    }

    // Updates leave by id.
    @PutMapping("/leaves/{id}")
    public ResponseEntity<Leave> updateLeaveById(@PathVariable("id") Long id, @RequestBody Leave leave) {
        Leave leave_ = leaveService.getLeaveById(id);

        if (leave_ == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND); // If specified leave to update is not FOUND return 404
                                                               // NOT FOUND.
        }

        try {
            leave_ = leaveService
                    .updateLeaveById(new Leave(leave.getEmployeeId(), leave.getDescription(), leave.getStartDate(),
                            leave.getEndDate(), leave.getApproved()), id);
            return new ResponseEntity<>(leave_, HttpStatus.OK); // On successful update, returns updated Entity with 200
                                                                // OK.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed returns 500
                                                                                 // SERVER ERROR.
        }
    }

    // Deletes all leaves.
    @DeleteMapping("/leaves")
    public ResponseEntity<Void> deleteAllLeaves() {
        try {
            leaveService.deleteAllLeaves();
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // If deletion was successul return 204 NO CONTENT.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed returns 500
                                                                                 // SERVER ERROR.
        }
    }

    // Deletes leave by id.
    @DeleteMapping("leaves/{id}")
    public ResponseEntity<Void> deleteLeaveById(@PathVariable("id") Long id) {
        try {
            leaveService.deleteLeaveById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // If deletion was successul return 204 NO CONTENT.
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // In case something failed returns 500
                                                                                 // SERVER ERROR.
        }
    }
}
