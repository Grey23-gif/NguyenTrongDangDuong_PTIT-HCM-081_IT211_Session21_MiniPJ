package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.entity.Appointment;
import com.rikkei.minipj.entity.AppointmentStatus;
import com.rikkei.minipj.service.AppointmentService;
import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.exception.ForbiddenActionException;
import com.rikkei.minipj.exception.ResourceNotFoundException;
import com.rikkei.minipj.security.SecurityUtil;
import com.rikkei.minipj.entity.Doctor;
import com.rikkei.minipj.service.DoctorService;
import com.rikkei.minipj.entity.Medicine;
import com.rikkei.minipj.service.MedicineService;
import com.rikkei.minipj.entity.Patient;
import com.rikkei.minipj.service.PatientService;
import com.rikkei.minipj.dto.request.PrescriptionCreateRequest;
import com.rikkei.minipj.dto.request.PrescriptionItemRequest;
import com.rikkei.minipj.dto.response.PrescriptionItemResponse;
import com.rikkei.minipj.dto.response.PrescriptionResponse;
import com.rikkei.minipj.mapper.PrescriptionMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class PrescriptionService {
    private static final Logger log = LoggerFactory.getLogger(PrescriptionService.class);

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final MedicineService medicineService;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            AppointmentService appointmentService,
            DoctorService doctorService,
            PatientService patientService,
            MedicineService medicineService
    ) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.medicineService = medicineService;
    }

    public PrescriptionResponse create(PrescriptionCreateRequest request) {
        Doctor doctor = doctorService.getCurrentDoctor();
        Appointment appointment = appointmentService.getAppointment(request.appointmentId());
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new ForbiddenActionException("Bác sĩ chỉ được kê đơn cho lịch khám của chính mình");
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Không thể kê đơn cho lịch khám đã hủy");
        }
        if (prescriptionRepository.existsByAppointment(appointment)) {
            throw new BadRequestException("Lịch khám này đã có đơn thuốc");
        }

        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);
        prescription.setDoctor(doctor);
        prescription.setPatient(appointment.getPatient());
        prescription.setDiagnosis(request.diagnosis().trim());
        prescription.setNote(clean(request.note()));
        request.items().stream()
                .map(this::toEntity)
                .forEach(prescription::addItem);
        appointment.setStatus(AppointmentStatus.COMPLETED);

        Prescription saved = prescriptionRepository.save(prescription);
        log.info("Bác sĩ {} đã tạo đơn thuốc {} cho bệnh nhân {}", doctor.getFullName(), saved.getId(), saved.getPatient().getFullName());
        return PrescriptionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse findByIdForCurrentUser(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn thuốc"));
        if (SecurityUtil.hasRole("ADMIN")) {
            return PrescriptionMapper.toResponse(prescription);
        }
        String username = SecurityUtil.currentUsername();
        boolean ownPatient = prescription.getPatient().getUser() != null
                && username.equals(prescription.getPatient().getUser().getUsername());
        boolean ownDoctor = prescription.getDoctor().getUser() != null
                && username.equals(prescription.getDoctor().getUser().getUsername());
        if (!ownPatient && !ownDoctor) {
            throw new ForbiddenActionException("Bạn không có quyền xem đơn thuốc này");
        }
        return PrescriptionMapper.toResponse(prescription);
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> findMyPatientPrescriptions() {
        Patient patient = patientService.getCurrentPatient();
        return prescriptionRepository.findByPatientOrderByCreatedAtDesc(patient).stream()
                .map(PrescriptionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> findMyDoctorPrescriptions() {
        Doctor doctor = doctorService.getCurrentDoctor();
        return prescriptionRepository.findByDoctorOrderByCreatedAtDesc(doctor).stream()
                .map(PrescriptionMapper::toResponse)
                .toList();
    }

    private PrescriptionItem toEntity(PrescriptionItemRequest request) {
        Medicine medicine = medicineService.getMedicine(request.medicineId());
        if (!medicine.isActive()) {
            throw new BadRequestException("Thuốc " + medicine.getName() + " đang bị vô hiệu hóa");
        }
        PrescriptionItem item = new PrescriptionItem();
        item.setMedicine(medicine);
        item.setDosage(request.dosage().trim());
        item.setQuantity(request.quantity());
        item.setInstruction(request.instruction().trim());
        return item;
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
