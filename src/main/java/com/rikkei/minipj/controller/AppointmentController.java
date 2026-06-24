package com.rikkei.minipj.controller;

import com.rikkei.minipj.service.*;

import com.rikkei.minipj.dto.request.AppointmentCreateRequest;
import com.rikkei.minipj.dto.response.AppointmentResponse;
import com.rikkei.minipj.dto.common.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(@Valid @RequestBody AppointmentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đặt lịch khám thành công", appointmentService.book(request)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public ApiResponse<List<AppointmentResponse>> findMyAppointments() {
        return ApiResponse.success("Lấy lịch khám cá nhân thành công", appointmentService.findMyAppointments());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AppointmentResponse> findById(@PathVariable Long id) {
        return ApiResponse.success("Lấy chi tiết lịch khám thành công", appointmentService.findByIdForCurrentUser(id));
    }
}
