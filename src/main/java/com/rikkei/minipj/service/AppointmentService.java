package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.dto.request.AppointmentCreateRequest;
import com.rikkei.minipj.dto.response.AppointmentResponse;
import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.exception.ForbiddenActionException;
import com.rikkei.minipj.exception.ResourceNotFoundException;
import com.rikkei.minipj.mapper.AppointmentMapper;
import com.rikkei.minipj.security.SecurityUtil;
import com.rikkei.minipj.entity.Doctor;
import com.rikkei.minipj.service.DoctorService;
import com.rikkei.minipj.entity.Patient;
import com.rikkei.minipj.service.PatientService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class AppointmentService {
    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorService doctorService,
            PatientService patientService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    public AppointmentResponse book(AppointmentCreateRequest request) {
        Patient patient = patientService.getCurrentPatient();
        if (!patient.isActive()) {
            throw new BadRequestException("Hồ sơ bệnh nhân đang bị vô hiệu hóa");
        }
        Doctor doctor = doctorService.getDoctor(request.doctorId());
        if (!doctor.isActive()) {
            throw new BadRequestException("Bác sĩ hiện không nhận lịch khám");
        }
        if (!request.appointmentTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Thời gian khám phải nằm trong tương lai");
        }
        if (appointmentRepository.existsByDoctorAndAppointmentTimeAndStatusNot(
                doctor,
                request.appointmentTime(),
                AppointmentStatus.CANCELLED
        )) {
            throw new BadRequestException("Khung giờ này đã có bệnh nhân đặt lịch");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentTime(request.appointmentTime());
        appointment.setReason(clean(request.reason()));
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Bệnh nhân {} đã đặt lịch với bác sĩ {} lúc {}", patient.getFullName(), doctor.getFullName(), saved.getAppointmentTime());
        return AppointmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findMyAppointments() {
        Patient patient = patientService.getCurrentPatient();
        return appointmentRepository.findByPatientOrderByAppointmentTimeDesc(patient).stream()
                .map(AppointmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findCurrentDoctorAppointments(LocalDate date) {
        Doctor doctor = doctorService.getCurrentDoctor();
        LocalDate workingDate = date == null ? LocalDate.now() : date;
        LocalDateTime start = workingDate.atStartOfDay();
        LocalDateTime end = workingDate.atTime(LocalTime.MAX);
        return appointmentRepository.findByDoctorAndAppointmentTimeBetweenOrderByAppointmentTimeAsc(doctor, start, end)
                .stream()
                .map(AppointmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse findByIdForCurrentUser(Long id) {
        return AppointmentMapper.toResponse(getAppointmentForCurrentUser(id));
    }

    public Appointment getAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch khám"));
    }

    public Appointment getAppointmentForCurrentUser(Long id) {
        Appointment appointment = getAppointment(id);
        if (SecurityUtil.hasRole("ADMIN")) {
            return appointment;
        }
        String username = SecurityUtil.currentUsername();
        boolean ownPatient = appointment.getPatient().getUser() != null
                && username.equals(appointment.getPatient().getUser().getUsername());
        boolean ownDoctor = appointment.getDoctor().getUser() != null
                && username.equals(appointment.getDoctor().getUser().getUsername());
        if (!ownPatient && !ownDoctor) {
            throw new ForbiddenActionException("Bạn không có quyền xem lịch khám này");
        }
        return appointment;
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
