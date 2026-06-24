package com.rikkei.minipj.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrescriptionItemRequest(
        @NotNull(message = "Thuốc không được để trống")
        Long medicineId,

        @NotBlank(message = "Liều dùng không được để trống")
        @Size(max = 255, message = "Liều dùng tối đa 255 ký tự")
        String dosage,

        @Min(value = 1, message = "Số lượng phải lớn hơn 0")
        int quantity,

        @NotBlank(message = "Hướng dẫn sử dụng không được để trống")
        @Size(max = 500, message = "Hướng dẫn sử dụng tối đa 500 ký tự")
        String instruction
) {
}
