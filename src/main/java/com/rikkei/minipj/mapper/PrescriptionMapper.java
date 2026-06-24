package com.rikkei.minipj.mapper;

import com.rikkei.minipj.dto.response.PrescriptionItemResponse;
import com.rikkei.minipj.dto.response.PrescriptionResponse;
import com.rikkei.minipj.entity.Prescription;
import com.rikkei.minipj.entity.PrescriptionItem;
import java.util.List;

public final class PrescriptionMapper {
    private PrescriptionMapper() {
    }

    public static PrescriptionResponse toResponse(Prescription prescription) {
        List<PrescriptionItemResponse> items = prescription.getItems().stream()
                .map(PrescriptionMapper::toItemResponse)
                .toList();
        return new PrescriptionResponse(
                prescription.getId(),
                prescription.getAppointment().getId(),
                prescription.getPatient().getId(),
                prescription.getPatient().getFullName(),
                prescription.getDoctor().getId(),
                prescription.getDoctor().getFullName(),
                prescription.getDiagnosis(),
                prescription.getNote(),
                items,
                prescription.getCreatedAt()
        );
    }

    private static PrescriptionItemResponse toItemResponse(PrescriptionItem item) {
        return new PrescriptionItemResponse(
                item.getId(),
                item.getMedicine().getId(),
                item.getMedicine().getName(),
                item.getMedicine().getUnit(),
                item.getDosage(),
                item.getQuantity(),
                item.getInstruction()
        );
    }
}
