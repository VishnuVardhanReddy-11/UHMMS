package com.vishnu.uhmms.controller;

import com.vishnu.uhmms.exception.ResourceNotFoundException;
import com.vishnu.uhmms.model.Student;
import com.vishnu.uhmms.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }
    // Create Student
    @PostMapping
    public Student createStudent( @Valid @RequestBody Student student) {
        if (student.getEmail() == null ||
                !student.getEmail().toLowerCase().endsWith("@vitstudent.ac.in")) {
            throw new ResourceNotFoundException("Only VIT Student emails are allowed");
        }
        return service.createStudent(student);
    }
    @GetMapping("/profile")
    public Student getProfile(Authentication authentication) {
        String email = authentication.getName();
        return service.getStudentByEmail(email);

    }

    // Get All Students
    @GetMapping
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    // Get Student By Id
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return service.getStudentById(id);
    }

    // Update Student
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id,
                                 @Valid @RequestBody Student student) {
        return service.updateStudent(id, student);
    }

    // Delete Student
    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
    }
}