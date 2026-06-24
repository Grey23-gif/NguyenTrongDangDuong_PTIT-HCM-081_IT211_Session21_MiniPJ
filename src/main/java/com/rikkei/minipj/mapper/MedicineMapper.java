package com.rikkei.minipj.mapper;

import com.rikkei.minipj.dto.response.MedicineResponse;
import com.rikkei.minipj.entity.Medicine;

public final class MedicineMapper {
    private MedicineMapper() {
    }

    public static MedicineResponse toResponse(Medicine medicine) {
        return new MedicineResponse(
                medicine.getId(),
                medicine.getName(),
                medicine.getActiveIngredient(),
                medicine.getUnit(),
                medicine.getSuggestedDosage(),
                medicine.getDescription(),
                medicine.isActive(),
                medicine.getCreatedAt()
        );
    }
}
