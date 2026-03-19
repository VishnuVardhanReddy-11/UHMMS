package com.vishnu.uhmms.controller;
import java.util.*;
import com.vishnu.uhmms.exception.ResourceNotFoundException;
import com.vishnu.uhmms.model.Admin;
import com.vishnu.uhmms.model.Complaint;
import com.vishnu.uhmms.model.ComplaintStatus;
import com.vishnu.uhmms.model.MaintenanceStaff;
import com.vishnu.uhmms.repository.ComplaintRepository;
import com.vishnu.uhmms.service.AdminService;
import com.vishnu.uhmms.service.ComplaintService;
import com.vishnu.uhmms.service.MaintenanceStaffService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ComplaintRepository complaintRepository;
    private final AdminService adminService;
    private final PasswordEncoder passwordEncoder;
    private final ComplaintService complaintService;
    private final MaintenanceStaffService maintenanceStaffService;

    public AdminController(ComplaintRepository complaintRepository, AdminService adminService,
                           PasswordEncoder passwordEncoder,
                           ComplaintService complaintService, MaintenanceStaffService maintenanceStaffService) {
        this.complaintRepository = complaintRepository;
        this.adminService = adminService;
        this.passwordEncoder = passwordEncoder;
        this.complaintService = complaintService;
        this.maintenanceStaffService = maintenanceStaffService;
    }

    @GetMapping("/staff/category/{category}")
    public List<MaintenanceStaff> getStaffByCategory(@PathVariable String category) {
        if(category.equalsIgnoreCase("Others")){
            return maintenanceStaffService.getAllStaff();
        }

        return maintenanceStaffService.getStaffBySpecialization(category);
    }

    @GetMapping("/stats")
    public Map<String, Long> getStats() {
        long total = complaintRepository.count();
        long pending = complaintRepository.countByStatus(ComplaintStatus.PENDING);
        long assigned = complaintRepository.countByStatus(ComplaintStatus.ASSIGNED);
        long inProgress = complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS);
        long completed = complaintRepository.countByStatus(ComplaintStatus.COMPLETED);
        long closed = complaintRepository.countByStatus(ComplaintStatus.CLOSED);

        return Map.of(
                "total", total,
                "pending", pending,
                "assigned", assigned,
                "inProgress", inProgress,
                "completed", completed,
                "closed", closed
        );
    }

    @PostMapping("/register")
    public Admin registerAdmin(@RequestBody Admin admin) {

        if (admin.getEmail() == null ||
                !admin.getEmail().toLowerCase().endsWith("@vit.ac.in")) {
            throw new ResourceNotFoundException("Only VIT Admin emails are allowed");
        }

        admin.setPassword(passwordEncoder.encode(admin.getPassword()));

        return adminService.createAdmin(admin);
    }

    @GetMapping("/complaints")
    public List<Complaint> getAllComplaints() {
        return complaintService.getAllComplaints();
    }

    @PutMapping("/complaints/{complaintId}/assign/{staffId}")
    public Complaint assignComplaint(@PathVariable Long complaintId,
                                     @PathVariable Long staffId) {
        return complaintService.assignComplaint(complaintId, staffId);
    }

    @GetMapping("/staff")
    public List<MaintenanceStaff> getAllStaff() {
        return maintenanceStaffService.getAllStaff();
    }
}