package com.rikkei.minipj.controller;

import com.rikkei.minipj.service.*;

import com.rikkei.minipj.dto.common.ApiResponse;
import com.rikkei.minipj.dto.request.MedicineCreateRequest;
import com.rikkei.minipj.dto.response.MedicineResponse;
import com.rikkei.minipj.dto.request.MedicineUpdateRequest;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/api/v1/medicines")
public class MedicineController {
    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<List<MedicineResponse>> findAll(@RequestParam(required = false) String keyword) {
        return ApiResponse.success("Lấy danh sách thuốc thành công", medicineService.findAll(keyword));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<MedicineResponse> findById(@PathVariable Long id) {
        return ApiResponse.success("Lấy thông tin thuốc thành công", medicineService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MedicineResponse>> create(@Valid @RequestBody MedicineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo thuốc thành công", medicineService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MedicineResponse> update(@PathVariable Long id, @Valid @RequestBody MedicineUpdateRequest request) {
        return ApiResponse.success("Cập nhật thuốc thành công", medicineService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> disable(@PathVariable Long id) {
        medicineService.disable(id);
        return ApiResponse.success("Đã vô hiệu hóa thuốc");
    }
}
