package com.rikkei.minipj.mapper;

import com.rikkei.minipj.dto.response.PatientResponse;
import com.rikkei.minipj.entity.Patient;
import com.rikkei.minipj.entity.UserAccount;

public final class PatientMapper {
    private PatientMapper() {
    }

    public static PatientResponse toResponse(Patient patient) {
        UserAccount user = patient.getUser();
        return new PatientResponse(
                patient.getId(),
                user == null ? null : user.getId(),
                user == null ? null : user.getUsername(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getMedicalHistory(),
                patient.isActive(),
                patient.getCreatedAt()
        );
    }
}
