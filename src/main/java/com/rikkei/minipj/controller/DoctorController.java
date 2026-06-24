package com.rikkei.minipj.controller;

import com.rikkei.minipj.service.*;

import com.rikkei.minipj.service.AppointmentService;
import com.rikkei.minipj.dto.response.AppointmentResponse;
import com.rikkei.minipj.dto.common.ApiResponse;
import com.rikkei.minipj.dto.request.DoctorCreateRequest;
import com.rikkei.minipj.dto.response.DoctorResponse;
import com.rikkei.minipj.dto.request.DoctorUpdateRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<DoctorResponse>> findAll() {
        return ApiResponse.success("Lấy danh sách bác sĩ thành công", doctorService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<DoctorResponse> findById(@PathVariable Long id) {
        return ApiResponse.success("Lấy thông tin bác sĩ thành công", doctorService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DoctorResponse>> create(@Valid @RequestBody DoctorCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo hồ sơ bác sĩ thành công", doctorService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DoctorResponse> update(@PathVariable Long id, @Valid @RequestBody DoctorUpdateRequest request) {
        return ApiResponse.success("Cập nhật hồ sơ bác sĩ thành công", doctorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> disable(@PathVariable Long id) {
        doctorService.disable(id);
        return ApiResponse.success("Đã vô hiệu hóa hồ sơ bác sĩ");
    }

    @GetMapping("/me/appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<List<AppointmentResponse>> findMyAppointments(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return ApiResponse.success("Lấy lịch khám của bác sĩ thành công", appointmentService.findCurrentDoctorAppointments(date));
    }
}
