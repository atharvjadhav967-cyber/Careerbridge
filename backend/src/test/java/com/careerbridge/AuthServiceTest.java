package com.careerbridge;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.Role;
import com.careerbridge.exception.ApiException;
import com.careerbridge.repository.*;
import com.careerbridge.security.JwtService;
import com.careerbridge.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users;
    @Mock StudentProfileRepository students;
    @Mock CompanyProfileRepository companies;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    @InjectMocks AuthService service;

    @Test
    void registerStudentSucceeds() {
        when(users.existsByEmail("s@x.com")).thenReturn(false);
        when(encoder.encode("password123")).thenReturn("hash");
        when(users.save(any())).thenAnswer(i -> i.getArgument(0));
        when(jwt.generate(any())).thenReturn("token");

        AuthResponse res = service.register(new RegisterRequest("S@x.com", "password123", Role.STUDENT, "Sam"));

        assertEquals("token", res.token());
        assertEquals(Role.STUDENT, res.role());
        verify(students).save(any());
    }

    @Test
    void registerDuplicateEmailFails() {
        when(users.existsByEmail("s@x.com")).thenReturn(true);
        ApiException ex = assertThrows(ApiException.class,
                () -> service.register(new RegisterRequest("s@x.com", "password123", Role.STUDENT, "Sam")));
        assertEquals(409, ex.getStatus().value());
    }

    @Test
    void cannotSelfRegisterAsAdmin() {
        assertThrows(ApiException.class,
                () -> service.register(new RegisterRequest("a@x.com", "password123", Role.ADMIN, "Evil")));
    }
}
