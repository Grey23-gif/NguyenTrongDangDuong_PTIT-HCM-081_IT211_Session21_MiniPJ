package com.rikkei.minipj.mapper;

import com.rikkei.minipj.dto.response.DoctorResponse;
import com.rikkei.minipj.entity.Doctor;
import com.rikkei.minipj.entity.UserAccount;

public final class DoctorMapper {
    private DoctorMapper() {
    }

    public static DoctorResponse toResponse(Doctor doctor) {
        UserAccount user = doctor.getUser();
        return new DoctorResponse(
                doctor.getId(),
                user == null ? null : user.getId(),
                user == null ? null : user.getUsername(),
                doctor.getFullName(),
                doctor.getSpecialty(),
                doctor.getPhone(),
                doctor.getEmail(),
                doctor.isActive(),
                doctor.getCreatedAt()
        );
    }
}
