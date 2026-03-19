package com.vishnu.uhmms.service;

import com.vishnu.uhmms.exception.ResourceNotFoundException;
import com.vishnu.uhmms.model.Admin;
import com.vishnu.uhmms.model.Complaint;
import com.vishnu.uhmms.repository.AdminRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final AdminRepository repository;

    public AdminService(AdminRepository repository) {
        this.repository = repository;
    }

    // Create
    public Admin createAdmin(Admin admin) {
        return repository.save(admin);
    }

    // Get All
    public List<Admin> getAllAdmins() {
        return repository.findAll();
    }

    // Get By Id
    public Admin getAdminById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

    }

    // Update Admin
    public Admin updateAdmin(Long id, Admin updatedAdmin) {
        Admin existing = getAdminById(id);

        existing.setName(updatedAdmin.getName());
        existing.setEmail(updatedAdmin.getEmail());
        existing.setEmployeeId(updatedAdmin.getEmployeeId());

        return repository.save(existing);
    }

    // Delete
    public void deleteAdmin(Long id) {
        repository.deleteById(id);
    }
}