package com.vishnu.uhmms.repository;

import com.vishnu.uhmms.model.Complaint;
import com.vishnu.uhmms.model.ComplaintStatus;
import com.vishnu.uhmms.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint,Long> {
    List<Complaint> findByStudent(Student student);
    List<Complaint> findByStaffEmail(String email);
        long countByStatus(ComplaintStatus status);

    }
