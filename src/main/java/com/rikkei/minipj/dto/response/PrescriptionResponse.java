package com.rikkei.minipj.dto.response;

import java.time.Instant;
import java.util.List;

public record PrescriptionResponse(
        Long id,
        Long appointmentId,
        Long patientId,
        String patientName,
        Long doctorId,
        String doctorName,
        String diagnosis,
        String note,
        List<PrescriptionItemResponse> items,
        Instant createdAt
) {
}
