package com.vishnu.uhmms.controller;

import com.vishnu.uhmms.model.Complaint;
import com.vishnu.uhmms.model.MaintenanceStaff;
import com.vishnu.uhmms.service.ComplaintService;
import com.vishnu.uhmms.service.MaintenanceStaffService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService service;
    private final MaintenanceStaffService maintenanceStaffService;
    public ComplaintController(ComplaintService service, MaintenanceStaffService maintenanceStaffService) {
        this.service = service;
        this.maintenanceStaffService = maintenanceStaffService;
    }

    // Create Complaint
    @PostMapping
    public Complaint createComplaint(@Valid @RequestBody Complaint complaint) {
        return service.createComplaint(complaint);
    }

    // Get All Complaints
    @GetMapping
    public List<Complaint> getAllComplaints() {
        return service.getAllComplaints();
    }

    // Get Complaint By Id
    @GetMapping("/{id}")
    public Complaint getComplaintById(@PathVariable Long id) {
        return service.getComplaintById(id);
    }

    // Update Complaint
    @PutMapping("/admin/{complaintId}/assign/{staffId}")
    public ResponseEntity<Complaint> assignStaff(
            @PathVariable Long complaintId,
            @PathVariable Long staffId) {

        MaintenanceStaff staff = maintenanceStaffService.getStaffById(staffId);
        return ResponseEntity.ok(
                service.assignComplaint(complaintId, staffId)
        );
    }

    @PutMapping("/staff/{complaintId}/start")
    public ResponseEntity<Complaint> startWork(@PathVariable Long complaintId) {
        return ResponseEntity.ok(
                service.startWork(complaintId)
        );
    }
    @PutMapping("/staff/{complaintId}/complete")
    public ResponseEntity<Complaint> completeWork(@PathVariable Long complaintId) {
        return ResponseEntity.ok(
                service.completeWork(complaintId)
        );
    }

    @PutMapping("/student/{complaintId}/close")
    public ResponseEntity<Complaint> closeComplaint(@PathVariable Long complaintId) {
        return ResponseEntity.ok(
                service.closeComplaint(complaintId)
        );
    }

    @PutMapping("/student/{complaintId}/reopen")
    public ResponseEntity<Complaint> reopenComplaint(@PathVariable Long complaintId) {
        return ResponseEntity.ok(
                service.reopenComplaint(complaintId)
        );
    }

    // Delete Complaint
    @DeleteMapping("/{id}")
    public void deleteComplaint(@PathVariable Long id) {
        service.deleteComplaint(id);
    }
}