package com.careerbridge.service;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.*;
import com.careerbridge.exception.ApiException;
import com.careerbridge.repository.*;
import com.careerbridge.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final StudentProfileRepository students;
    private final CompanyProfileRepository companies;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    /** User + profile are created in ONE transaction: either both exist or neither. */
    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (r.role() == Role.ADMIN) throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid role");
        String email = r.email().toLowerCase();
        if (users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT, "Email already registered");

        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(r.password()));   // BCrypt hash, never store plain text
        u.setRole(r.role());
        users.save(u);

        if (r.role() == Role.STUDENT) {
            StudentProfile p = new StudentProfile();
            p.setUser(u);
            p.setFullName(r.name());
            students.save(p);
        } else {
            CompanyProfile c = new CompanyProfile();
            c.setUser(u);
            c.setName(r.name());
            companies.save(c);
        }
        return new AuthResponse(jwt.generate(u), u.getRole(), u.getEmail(), r.name());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!encoder.matches(r.password(), u.getPasswordHash()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        if (!u.isEnabled()) throw new ApiException(HttpStatus.FORBIDDEN, "Account disabled");
        return new AuthResponse(jwt.generate(u), u.getRole(), u.getEmail(), displayName(u));
    }

    private String displayName(User u) {
        return switch (u.getRole()) {
            case STUDENT -> students.findByUserId(u.getId()).map(StudentProfile::getFullName).orElse(u.getEmail());
            case COMPANY -> companies.findByUserId(u.getId()).map(CompanyProfile::getName).orElse(u.getEmail());
            case ADMIN -> "Admin";
        };
    }
}
