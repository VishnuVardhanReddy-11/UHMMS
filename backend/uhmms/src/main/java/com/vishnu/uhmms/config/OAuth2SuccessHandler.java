package com.vishnu.uhmms.config;

import com.vishnu.uhmms.model.Role;
import com.vishnu.uhmms.model.Student;
import com.vishnu.uhmms.repository.StudentRepository;
import com.vishnu.uhmms.service.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final StudentRepository studentRepository;

    public OAuth2SuccessHandler(JwtService jwtService,
                                StudentRepository studentRepository) {
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        // 🔒 Domain restriction
        if (email == null || !email.endsWith("@vitstudent.ac.in")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Only VIT student email allowed");
            return;
        }

        // Create student if not exists
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not registered in system"));

        // Generate JWT
        String token = jwtService.generateToken(
                student.getEmail(),
                student.getRole().name()
        );

        // Return token as JSON
        String redirectUrl = "http://localhost:5173/oauth-success?token=" + token;
        response.sendRedirect(redirectUrl);
    }
}