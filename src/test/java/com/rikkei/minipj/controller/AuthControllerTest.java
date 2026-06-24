package com.rikkei.minipj.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.rikkei.minipj.controller.AuthController;
import com.rikkei.minipj.dto.response.AuthResponse;
import com.rikkei.minipj.dto.request.LoginRequest;
import com.rikkei.minipj.dto.response.UserResponse;
import com.rikkei.minipj.entity.Role;
import com.rikkei.minipj.exception.GlobalExceptionHandler;
import com.rikkei.minipj.service.AuthService;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock
    private AuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_shouldReturnTokenPair_whenCredentialIsValid() throws Exception {
        AuthResponse response = new AuthResponse(
                "Bearer",
                "access-token",
                Instant.now().plusSeconds(1800),
                "refresh-token",
                Instant.now().plusSeconds(86400),
                new UserResponse(1L, "admin", "Quản trị viên Eco-Health", Role.ADMIN, true, Instant.now())
        );
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"admin123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("access-token"))
                .andExpect(jsonPath("$.data.refreshToken").value("refresh-token"));
    }
}
