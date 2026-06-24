package com.rikkei.minipj.controller;

import com.rikkei.minipj.service.*;

import com.rikkei.minipj.dto.common.ApiResponse;
import com.rikkei.minipj.dto.request.PrescriptionCreateRequest;
import com.rikkei.minipj.dto.response.PrescriptionResponse;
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
@RequestMapping("/api/v1")
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping("/prescriptions")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> create(@Valid @RequestBody PrescriptionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("TÃ¡ÂºÂ¡o Ã„â€˜Ã†Â¡n thuÃ¡Â»â€˜c thÃƒÂ nh cÃƒÂ´ng", prescriptionService.create(request)));
    }

    @GetMapping("/prescriptions/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<PrescriptionResponse> findById(@PathVariable Long id) {
        return ApiResponse.success("LÃ¡ÂºÂ¥y chi tiÃ¡ÂºÂ¿t Ã„â€˜Ã†Â¡n thuÃ¡Â»â€˜c thÃƒÂ nh cÃƒÂ´ng", prescriptionService.findByIdForCurrentUser(id));
    }

    @GetMapping("/patients/me/prescriptions")
    @PreAuthorize("hasRole('PATIENT')")
    public ApiResponse<List<PrescriptionResponse>> findMyPatientPrescriptions() {
        return ApiResponse.success("LÃ¡ÂºÂ¥y lÃ¡Â»â€¹ch sÃ¡Â»Â­ Ã„â€˜Ã†Â¡n thuÃ¡Â»â€˜c cÃƒÂ¡ nhÃƒÂ¢n thÃƒÂ nh cÃƒÂ´ng", prescriptionService.findMyPatientPrescriptions());
    }

    @GetMapping("/doctors/me/prescriptions")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<List<PrescriptionResponse>> findMyDoctorPrescriptions() {
        return ApiResponse.success("LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Ã„â€˜Ã†Â¡n thuÃ¡Â»â€˜c cÃ¡Â»Â§a bÃƒÂ¡c sÃ„Â© thÃƒÂ nh cÃƒÂ´ng", prescriptionService.findMyDoctorPrescriptions());
    }
}
