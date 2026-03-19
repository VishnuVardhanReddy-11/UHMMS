package com.vishnu.uhmms.controller;

import com.vishnu.uhmms.dto.LoginRequest;
import com.vishnu.uhmms.model.Admin;
import com.vishnu.uhmms.model.MaintenanceStaff;
import com.vishnu.uhmms.model.Student;
import com.vishnu.uhmms.repository.AdminRepository;
import com.vishnu.uhmms.repository.MaintenanceStaffRepository;
import com.vishnu.uhmms.repository.StudentRepository;
import com.vishnu.uhmms.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    private final MaintenanceStaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(StudentRepository studentRepository,
                          AdminRepository adminRepository,
                          MaintenanceStaffRepository staffRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {

        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        String email = request.getEmail();
        String password = request.getPassword();

        // 1️⃣ Check Student
        var studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isPresent()) {

            Student student = studentOpt.get();
            if (!email.endsWith("@vitstudent.ac.in")) {
                throw new RuntimeException("Student must use @vitstudent.ac.in email");
            }
            if (!passwordEncoder.matches(password, student.getPassword())) {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
            }

            String token = jwtService.generateToken(
                    student.getEmail(),
                    student.getRole().name()
            );

            return ResponseEntity.ok(Map.of("token", token));
        }

        // 2️⃣ Check Admin
        var adminOpt = adminRepository.findByEmail(email);
        if (adminOpt.isPresent()) {

            Admin admin = adminOpt.get();

            if (!email.endsWith("@vit.ac.in")) {
                throw new RuntimeException("Admin must use @vit.ac.in email");
            }

            if (!passwordEncoder.matches(password, admin.getPassword())) {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
            }

            String token = jwtService.generateToken(
                    admin.getEmail(),
                    admin.getRole().name()
            );

            return ResponseEntity.ok(Map.of("token", token));
        }

        // 3️⃣ Check Maintenance Staff
        var staffOpt = staffRepository.findByEmail(email);
        if (staffOpt.isPresent()) {

            MaintenanceStaff staff = staffOpt.get();

            if (!email.endsWith("@vit.ac.in")) {
                throw new RuntimeException("Staff must use @vit.ac.in email");
            }

            if (!passwordEncoder.matches(password, staff.getPassword())) {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
            }

            String token = jwtService.generateToken(
                    staff.getEmail(),
                    staff.getRole().name()
            );

            return ResponseEntity.ok(Map.of("token", token));
        }

        return ResponseEntity.status(401)
                .body(Map.of("error", "Invalid credentials"));
    }
}