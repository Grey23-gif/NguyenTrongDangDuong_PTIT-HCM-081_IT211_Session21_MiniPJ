package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.exception.ResourceNotFoundException;
import com.rikkei.minipj.security.SecurityUtil;
import com.rikkei.minipj.dto.request.PatientCreateRequest;
import com.rikkei.minipj.dto.response.PatientResponse;
import com.rikkei.minipj.dto.request.PatientUpdateRequest;
import com.rikkei.minipj.mapper.PatientMapper;
import com.rikkei.minipj.entity.Role;
import com.rikkei.minipj.entity.UserAccount;
import com.rikkei.minipj.repository.UserRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class PatientService {
    private static final Logger log = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientService(PatientRepository patientRepository, UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> findAll() {
        return patientRepository.findAll().stream()
                .map(PatientMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse findById(Long id) {
        return PatientMapper.toResponse(getPatient(id));
    }

    @Transactional(readOnly = true)
    public PatientResponse findMe() {
        return PatientMapper.toResponse(getCurrentPatient());
    }

    @Transactional(readOnly = true)
    public Patient getCurrentPatient() {
        return patientRepository.findByUserUsername(SecurityUtil.currentUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa liên kết hồ sơ bệnh nhân"));
    }

    public PatientResponse create(PatientCreateRequest request) {
        Patient patient = new Patient();
        patient.setUser(resolvePatientUser(request.userId()));
        applyCreate(patient, request);
        Patient saved = patientRepository.save(patient);
        log.info("ADMIN đã tạo hồ sơ bệnh nhân {}", saved.getFullName());
        return PatientMapper.toResponse(saved);
    }

    public PatientResponse update(Long id, PatientUpdateRequest request) {
        Patient patient = getPatient(id);
        applyUpdate(patient, request, true);
        log.info("ADMIN đã cập nhật hồ sơ bệnh nhân {}", patient.getFullName());
        return PatientMapper.toResponse(patient);
    }

    public PatientResponse updateMe(PatientUpdateRequest request) {
        Patient patient = getCurrentPatient();
        applyUpdate(patient, request, false);
        log.info("Bệnh nhân {} đã cập nhật hồ sơ cá nhân", patient.getFullName());
        return PatientMapper.toResponse(patient);
    }

    public void disable(Long id) {
        Patient patient = getPatient(id);
        patient.setActive(false);
        log.info("ADMIN đã vô hiệu hóa hồ sơ bệnh nhân {}", patient.getFullName());
    }

    public Patient getPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bệnh nhân"));
    }

    private void applyCreate(Patient patient, PatientCreateRequest request) {
        patient.setFullName(request.fullName().trim());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(clean(request.gender()));
        patient.setPhone(clean(request.phone()));
        patient.setEmail(clean(request.email()));
        patient.setAddress(clean(request.address()));
        patient.setMedicalHistory(clean(request.medicalHistory()));
        if (request.active() != null) {
            patient.setActive(request.active());
        }
    }

    private void applyUpdate(Patient patient, PatientUpdateRequest request, boolean adminMode) {
        if (adminMode && request.userId() != null) {
            patient.setUser(resolvePatientUser(request.userId()));
        }
        if (StringUtils.hasText(request.fullName())) {
            patient.setFullName(request.fullName().trim());
        }
        if (request.dateOfBirth() != null) {
            patient.setDateOfBirth(request.dateOfBirth());
        }
        if (request.gender() != null) {
            patient.setGender(clean(request.gender()));
        }
        if (request.phone() != null) {
            patient.setPhone(clean(request.phone()));
        }
        if (request.email() != null) {
            patient.setEmail(clean(request.email()));
        }
        if (request.address() != null) {
            patient.setAddress(clean(request.address()));
        }
        if (request.medicalHistory() != null) {
            patient.setMedicalHistory(clean(request.medicalHistory()));
        }
        if (adminMode && request.active() != null) {
            patient.setActive(request.active());
        }
    }

    private UserAccount resolvePatientUser(Long userId) {
        if (userId == null) {
            return null;
        }
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản liên kết"));
        if (user.getRole() != Role.PATIENT) {
            throw new BadRequestException("Tài khoản liên kết phải có vai trò PATIENT");
        }
        return user;
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
