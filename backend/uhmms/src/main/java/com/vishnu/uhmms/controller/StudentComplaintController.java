package com.vishnu.uhmms.controller;

import com.vishnu.uhmms.model.Complaint;
import com.vishnu.uhmms.service.ComplaintService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentComplaintController {

    private final ComplaintService complaintService;

    public StudentComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/complaints")
    public Complaint createComplaint(@RequestBody Complaint complaint) {
        return complaintService.createComplaint(complaint);
    }

    @GetMapping("/complaints")
    public List<Complaint> getMyComplaints() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return complaintService.getComplaintsByStudent(email);
    }
    @PutMapping("/complaints/{id}/close")
    public Complaint closeComplaint(@PathVariable Long id) {
        return complaintService.closeComplaint(id);
    }
    @PutMapping("/complaints/{id}/reopen")
    public Complaint reopenComplaint(@PathVariable Long id) {
        return complaintService.reopenComplaint(id);
    }
}