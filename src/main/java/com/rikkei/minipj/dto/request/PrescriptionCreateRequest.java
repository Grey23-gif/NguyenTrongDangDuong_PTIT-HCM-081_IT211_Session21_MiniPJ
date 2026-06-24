package com.rikkei.minipj.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PrescriptionCreateRequest(
        @NotNull(message = "Lịch khám không được để trống")
        Long appointmentId,

        @NotBlank(message = "Chẩn đoán không được để trống")
        @Size(max = 500, message = "Chẩn đoán tối đa 500 ký tự")
        String diagnosis,

        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String note,

        @Valid
        @NotEmpty(message = "Đơn thuốc phải có ít nhất một thuốc")
        List<PrescriptionItemRequest> items
) {
}
