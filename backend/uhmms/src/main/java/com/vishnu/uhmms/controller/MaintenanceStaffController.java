package com.vishnu.uhmms.controller;

import com.vishnu.uhmms.exception.ResourceNotFoundException;
import com.vishnu.uhmms.model.MaintenanceStaff;
import com.vishnu.uhmms.service.MaintenanceStaffService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.vishnu.uhmms.model.Complaint;
import com.vishnu.uhmms.service.ComplaintService;
import org.springframework.security.core.Authentication;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
public class MaintenanceStaffController {

    private final MaintenanceStaffService staffService;
    private final PasswordEncoder passwordEncoder;
    private final ComplaintService complaintService;

    public MaintenanceStaffController(MaintenanceStaffService staffService,
                                      PasswordEncoder passwordEncoder, ComplaintService complaintService) {
        this.staffService = staffService;
        this.passwordEncoder = passwordEncoder;
        this.complaintService = complaintService;
    }

    @PostMapping("/register")
    public MaintenanceStaff registerStaff(@RequestBody MaintenanceStaff staff) {
        if (staff.getEmail() == null ||
                !staff.getEmail().toLowerCase().endsWith("@vit.ac.in")) {
            throw new ResourceNotFoundException("Only VIT Staff emails are allowed");
        }
        staff.setPassword(passwordEncoder.encode(staff.getPassword()));
        return staffService.createStaff(staff);
    }

    // Get complaints assigned to logged staff
    @GetMapping("/complaints")
    public List<Complaint> getAssignedComplaints(Authentication authentication) {

        String email = authentication.getName();

        return complaintService.getComplaintsForStaff(email);
    }


    // Start work
    @PutMapping("/complaints/{id}/start")
    public Complaint startWork(@PathVariable Long id) {

        return complaintService.startWork(id);
    }


    // Complete work
    @PutMapping("/complaints/{id}/complete")
    public Complaint completeWork(@PathVariable Long id) {

        return complaintService.completeWork(id);
    }
}