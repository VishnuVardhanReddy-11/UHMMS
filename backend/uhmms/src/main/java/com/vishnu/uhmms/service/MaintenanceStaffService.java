package com.vishnu.uhmms.service;

import com.vishnu.uhmms.exception.ResourceNotFoundException;
import com.vishnu.uhmms.model.MaintenanceStaff;
import com.vishnu.uhmms.repository.MaintenanceStaffRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaintenanceStaffService {

    private final MaintenanceStaffRepository repository;

    public MaintenanceStaffService(MaintenanceStaffRepository repository) {
        this.repository = repository;
    }

    // Create
    public MaintenanceStaff createStaff(MaintenanceStaff staff) {
        return repository.save(staff);
    }

    // Get All
    public List<MaintenanceStaff> getAllStaff() {
        return repository.findAll();
    }

    // Get By Id
    public MaintenanceStaff getStaffById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
    }

    public List<MaintenanceStaff> getStaffBySpecialization(String specialization) {
        return repository.findBySpecialization(specialization);
    }
    // Update
    public MaintenanceStaff updateStaff(Long id, MaintenanceStaff updatedStaff) {
        MaintenanceStaff existing = getStaffById(id);

        existing.setName(updatedStaff.getName());
        existing.setEmail(updatedStaff.getEmail());
        existing.setPhone(updatedStaff.getPhone());
        existing.setSpecialization(updatedStaff.getSpecialization());

        return repository.save(existing);
    }

    // Delete
    public void deleteStaff(Long id) {
        repository.deleteById(id);
    }
}