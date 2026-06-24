package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.exception.ResourceNotFoundException;
import com.rikkei.minipj.security.SecurityUtil;
import com.rikkei.minipj.dto.request.DoctorCreateRequest;
import com.rikkei.minipj.dto.response.DoctorResponse;
import com.rikkei.minipj.dto.request.DoctorUpdateRequest;
import com.rikkei.minipj.mapper.DoctorMapper;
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
public class DoctorService {
    private static final Logger log = LoggerFactory.getLogger(DoctorService.class);

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorService(DoctorRepository doctorRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> findAll() {
        return doctorRepository.findAll().stream()
                .map(DoctorMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse findById(Long id) {
        return DoctorMapper.toResponse(getDoctor(id));
    }

    @Transactional(readOnly = true)
    public Doctor getCurrentDoctor() {
        return doctorRepository.findByUserUsername(SecurityUtil.currentUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa liên kết hồ sơ bác sĩ"));
    }

    public DoctorResponse create(DoctorCreateRequest request) {
        Doctor doctor = new Doctor();
        doctor.setUser(resolveDoctorUser(request.userId()));
        doctor.setFullName(request.fullName().trim());
        doctor.setSpecialty(request.specialty().trim());
        doctor.setPhone(clean(request.phone()));
        doctor.setEmail(clean(request.email()));
        if (request.active() != null) {
            doctor.setActive(request.active());
        }
        Doctor saved = doctorRepository.save(doctor);
        log.info("ADMIN đã tạo hồ sơ bác sĩ {}", saved.getFullName());
        return DoctorMapper.toResponse(saved);
    }

    public DoctorResponse update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = getDoctor(id);
        if (request.userId() != null) {
            doctor.setUser(resolveDoctorUser(request.userId()));
        }
        if (StringUtils.hasText(request.fullName())) {
            doctor.setFullName(request.fullName().trim());
        }
        if (StringUtils.hasText(request.specialty())) {
            doctor.setSpecialty(request.specialty().trim());
        }
        if (request.phone() != null) {
            doctor.setPhone(clean(request.phone()));
        }
        if (request.email() != null) {
            doctor.setEmail(clean(request.email()));
        }
        if (request.active() != null) {
            doctor.setActive(request.active());
        }
        log.info("ADMIN đã cập nhật hồ sơ bác sĩ {}", doctor.getFullName());
        return DoctorMapper.toResponse(doctor);
    }

    public void disable(Long id) {
        Doctor doctor = getDoctor(id);
        doctor.setActive(false);
        log.info("ADMIN đã vô hiệu hóa hồ sơ bác sĩ {}", doctor.getFullName());
    }

    public Doctor getDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bác sĩ"));
    }

    private UserAccount resolveDoctorUser(Long userId) {
        if (userId == null) {
            return null;
        }
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản liên kết"));
        if (user.getRole() != Role.DOCTOR) {
            throw new BadRequestException("Tài khoản liên kết phải có vai trò DOCTOR");
        }
        return user;
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
