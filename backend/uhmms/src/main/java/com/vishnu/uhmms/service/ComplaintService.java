    package com.vishnu.uhmms.service;

    import com.vishnu.uhmms.exception.ResourceNotFoundException;
    import com.vishnu.uhmms.model.*;
    import com.vishnu.uhmms.repository.ComplaintCategoryRepository;
    import com.vishnu.uhmms.repository.ComplaintRepository;
    import com.vishnu.uhmms.repository.MaintenanceStaffRepository;
    import com.vishnu.uhmms.repository.StudentRepository;
    import org.springframework.messaging.simp.SimpMessagingTemplate;
    import org.springframework.security.core.context.SecurityContextHolder;
    import org.springframework.stereotype.Service;

    import java.time.LocalDateTime;
    import java.util.List;

    @Service
    public class ComplaintService {

        private final SimpMessagingTemplate messagingTemplate;
        private final ComplaintRepository repository;
        private final StudentRepository studentRepository;
        private final ComplaintCategoryRepository categoryRepository;
        private final MaintenanceStaffRepository maintenanceStaffRepository;

        public ComplaintService(
                SimpMessagingTemplate messagingTemplate,
                ComplaintRepository repository,
                StudentRepository studentRepository,
                ComplaintCategoryRepository categoryRepository,
                MaintenanceStaffRepository maintenanceStaffRepository
        ) {
            this.messagingTemplate = messagingTemplate;
            this.repository = repository;
            this.studentRepository = studentRepository;
            this.categoryRepository = categoryRepository;
            this.maintenanceStaffRepository = maintenanceStaffRepository;
        }

        // =========================
        // Create Complaint (STUDENT)
        // =========================

        public Complaint createComplaint(Complaint complaint) {

            String email = SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getName();

            Student student = studentRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            ComplaintCategory category = categoryRepository.findById(
                    complaint.getCategory().getCategoryId()
            ).orElseThrow(() -> new RuntimeException("Category not found"));

            complaint.setStudent(student);
            complaint.setCategory(category);
            complaint.setStatus(ComplaintStatus.PENDING);
            complaint.setCreatedAt(LocalDateTime.now());
            complaint.setUpdatedAt(LocalDateTime.now());

            Complaint savedComplaint = repository.save(complaint);

            messagingTemplate.convertAndSend("/topic/complaints", savedComplaint);

            return savedComplaint;
        }

        // =========================
        // Get All Complaints (ADMIN)
        // =========================

        public List<Complaint> getAllComplaints() {
            return repository.findAll();
        }

        // =========================
        // Assign Complaint (ADMIN)
        // =========================

        public Complaint assignComplaint(Long complaintId, Long staffId) {

            Complaint complaint = repository.findById(complaintId)
                    .orElseThrow(() -> new RuntimeException("Complaint not found"));

            MaintenanceStaff staff = maintenanceStaffRepository.findById(staffId)
                    .orElseThrow(() -> new RuntimeException("Staff not found"));

            if (complaint.getStatus() != ComplaintStatus.PENDING &&
                    complaint.getStatus() != ComplaintStatus.REOPENED) {
                throw new RuntimeException("Complaint cannot be assigned in current state");
            }

            complaint.setStaff(staff);
            complaint.setStatus(ComplaintStatus.ASSIGNED);
            complaint.setUpdatedAt(LocalDateTime.now());

            Complaint updatedComplaint = repository.save(complaint);

            // Notify everyone (admin dashboards)
            messagingTemplate.convertAndSend("/topic/complaints", updatedComplaint);

            // Notify specific staff
            messagingTemplate.convertAndSend(
                    "/topic/staff/" + staff.getEmail(),
                    updatedComplaint
            );

            return updatedComplaint;
        }

        // =========================
        // Get Complaint By Id
        // =========================

        public Complaint getComplaintById(Long id) {
            return repository.findById(id)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Complaint not found"));
        }

        // =========================
        // Start Work (STAFF)
        // =========================

        public Complaint startWork(Long complaintId) {

            Complaint complaint = getComplaintById(complaintId);

            if (complaint.getStatus() != ComplaintStatus.ASSIGNED) {
                throw new RuntimeException("Work can only start after assignment");
            }

            complaint.setStatus(ComplaintStatus.IN_PROGRESS);
            complaint.setUpdatedAt(LocalDateTime.now());

            Complaint updatedComplaint = repository.save(complaint);

            messagingTemplate.convertAndSend("/topic/complaints", updatedComplaint);

            return updatedComplaint;
        }

        // =========================
        // Complete Work (STAFF)
        // =========================

        public Complaint completeWork(Long complaintId) {

            Complaint complaint = getComplaintById(complaintId);

            if (complaint.getStatus() != ComplaintStatus.IN_PROGRESS) {
                throw new RuntimeException("Complaint must be in progress");
            }

            complaint.setStatus(ComplaintStatus.COMPLETED);
            complaint.setUpdatedAt(LocalDateTime.now());

            Complaint updatedComplaint = repository.save(complaint);

            messagingTemplate.convertAndSend("/topic/complaints", updatedComplaint);

            return updatedComplaint;
        }

        // =========================
        // Close Complaint (STUDENT)
        // =========================

        public Complaint closeComplaint(Long complaintId) {

            Complaint complaint = getComplaintById(complaintId);

            if (complaint.getStatus() != ComplaintStatus.COMPLETED) {
                throw new RuntimeException("Only completed complaints can be closed");
            }

            complaint.setStatus(ComplaintStatus.CLOSED);
            complaint.setUpdatedAt(LocalDateTime.now());

            Complaint updatedComplaint = repository.save(complaint);

            messagingTemplate.convertAndSend("/topic/complaints", updatedComplaint);

            return updatedComplaint;
        }

        // =========================
        // Reopen Complaint (STUDENT)
        // =========================

        public Complaint reopenComplaint(Long complaintId) {

            Complaint complaint = getComplaintById(complaintId);

            if (complaint.getStatus() != ComplaintStatus.CLOSED) {
                throw new RuntimeException("Only closed complaints can be reopened");
            }

            complaint.setStatus(ComplaintStatus.REOPENED);
            complaint.setStaff(null);
            complaint.setUpdatedAt(LocalDateTime.now());

            Complaint updatedComplaint = repository.save(complaint);

            messagingTemplate.convertAndSend("/topic/complaints", updatedComplaint);

            return updatedComplaint;
        }

        // =========================
        // Delete Complaint (ADMIN)
        // =========================

        public void deleteComplaint(Long id) {
            repository.deleteById(id);
        }

        // =========================
        // Student Complaint List
        // =========================

        public List<Complaint> getComplaintsByStudent(String email) {

            Student student = studentRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            return repository.findByStudent(student);
        }

        // =========================
        // Staff Complaint List
        // =========================

        public List<Complaint> getComplaintsForStaff(String email) {
            return repository.findByStaffEmail(email);
        }
    }