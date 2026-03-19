package com.vishnu.uhmms.repository;

import com.vishnu.uhmms.model.MaintenanceStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceStaffRepository extends JpaRepository<MaintenanceStaff,Long> {
    Optional<MaintenanceStaff> findByEmail(String email);
    List<MaintenanceStaff> findBySpecialization(String specialization);
}
