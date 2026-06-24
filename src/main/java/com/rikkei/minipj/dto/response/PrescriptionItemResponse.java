package com.rikkei.minipj.dto.response;

public record PrescriptionItemResponse(
        Long id,
        Long medicineId,
        String medicineName,
        String unit,
        String dosage,
        int quantity,
        String instruction
) {
}
