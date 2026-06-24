package com.rikkei.minipj.dto.request;

import jakarta.validation.constraints.Size;

public record MedicineUpdateRequest(
        @Size(max = 120, message = "Tên thuốc tối đa 120 ký tự")
        String name,

        @Size(max = 120, message = "Hoạt chất tối đa 120 ký tự")
        String activeIngredient,

        @Size(max = 40, message = "Đơn vị tính tối đa 40 ký tự")
        String unit,

        @Size(max = 255, message = "Liều dùng gợi ý tối đa 255 ký tự")
        String suggestedDosage,

        @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự")
        String description,

        Boolean active
) {
}
