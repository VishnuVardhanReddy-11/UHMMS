package com.vishnu.uhmms.service;

import com.vishnu.uhmms.exception.ResourceNotFoundException;
import com.vishnu.uhmms.model.Student;
import com.vishnu.uhmms.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final PasswordEncoder passwordEncoder;
    private final StudentRepository repository;

    public StudentService(PasswordEncoder passwordEncoder, StudentRepository repository) {
        this.passwordEncoder = passwordEncoder;
        this.repository = repository;
    }

    public Student getStudentByEmail(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    // Create Student
    public Student createStudent(Student student) {
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        return repository.save(student);
    }

    // Get All Students
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // Get Student By ID
    public Student getStudentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    //Update
    public Student updateStudent(Long id, Student updatedStudent) {
        Student existing = getStudentById(id);

        existing.setName(updatedStudent.getName());
        existing.setEmail(updatedStudent.getEmail());
        existing.setHostelBlock(updatedStudent.getHostelBlock());
        existing.setRoomNo(updatedStudent.getRoomNo());

        return repository.save(existing);
    }

    // Delete Student
    public void deleteStudent(Long id) {
        repository.deleteById(id);
    }
}
