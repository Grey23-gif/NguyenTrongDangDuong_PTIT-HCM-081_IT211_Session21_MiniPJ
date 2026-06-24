package com.rikkei.minipj.dto.response;

import java.time.Instant;

public record MedicineResponse(
        Long id,
        String name,
        String activeIngredient,
        String unit,
        String suggestedDosage,
        String description,
        boolean active,
        Instant createdAt
) {
}
