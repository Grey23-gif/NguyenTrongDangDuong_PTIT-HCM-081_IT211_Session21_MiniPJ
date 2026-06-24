package com.rikkei.minipj.config;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.entity.Doctor;
import com.rikkei.minipj.repository.DoctorRepository;
import com.rikkei.minipj.entity.Medicine;
import com.rikkei.minipj.repository.MedicineRepository;
import com.rikkei.minipj.entity.Patient;
import com.rikkei.minipj.repository.PatientRepository;
import com.rikkei.minipj.entity.Role;
import com.rikkei.minipj.entity.UserAccount;
import com.rikkei.minipj.repository.UserRepository;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            MedicineRepository medicineRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.medicineRepository = medicineRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        UserAccount admin = saveUser("admin", "admin123", "Quản trị viên Eco-Health", Role.ADMIN);
        UserAccount doctorOne = saveUser("doctor1", "doctor123", "Bác sĩ Nguyễn An", Role.DOCTOR);
        UserAccount doctorTwo = saveUser("doctor2", "doctor123", "Bác sĩ Trần Bình", Role.DOCTOR);
        UserAccount patientOne = saveUser("patient1", "patient123", "Bệnh nhân Lê Chi", Role.PATIENT);
        UserAccount patientTwo = saveUser("patient2", "patient123", "Bệnh nhân Phạm Duy", Role.PATIENT);

        saveDoctor(doctorOne, "Bác sĩ Nguyễn An", "Nội tổng quát", "0901000001", "nguyen.an@eco-health.vn");
        saveDoctor(doctorTwo, "Bác sĩ Trần Bình", "Tim mạch", "0901000002", "tran.binh@eco-health.vn");

        savePatient(patientOne, "Bệnh nhân Lê Chi", LocalDate.of(1998, 5, 12), "Nữ", "0912000001", "le.chi@example.com");
        savePatient(patientTwo, "Bệnh nhân Phạm Duy", LocalDate.of(1995, 9, 21), "Nam", "0912000002", "pham.duy@example.com");

        saveMedicine("Paracetamol 500mg", "Paracetamol", "viên", "1 viên/lần, ngày 2-3 lần", "Giảm đau, hạ sốt thông dụng");
        saveMedicine("Amoxicillin 500mg", "Amoxicillin", "viên", "Theo chỉ định bác sĩ", "Kháng sinh nhóm penicillin");
        saveMedicine("Oresol", "ORS", "gói", "Pha theo hướng dẫn trên bao bì", "Bù nước và điện giải");

        log.info("Đã khởi tạo dữ liệu demo cho MediCore API");
        log.info("Tài khoản demo: admin/admin123, doctor1/doctor123, doctor2/doctor123, patient1/patient123, patient2/patient123");
        log.info("Tài khoản admin seed: {}", admin.getUsername());
    }

    private UserAccount saveUser(String username, String rawPassword, String fullName, Role role) {
        UserAccount user = new UserAccount(username, passwordEncoder.encode(rawPassword), fullName, role);
        return userRepository.save(user);
    }

    private void saveDoctor(UserAccount user, String fullName, String specialty, String phone, String email) {
        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setFullName(fullName);
        doctor.setSpecialty(specialty);
        doctor.setPhone(phone);
        doctor.setEmail(email);
        doctorRepository.save(doctor);
    }

    private void savePatient(UserAccount user, String fullName, LocalDate dateOfBirth, String gender, String phone, String email) {
        Patient patient = new Patient();
        patient.setUser(user);
        patient.setFullName(fullName);
        patient.setDateOfBirth(dateOfBirth);
        patient.setGender(gender);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress("Hà Nội");
        patient.setMedicalHistory("Chưa ghi nhận bệnh nền nghiêm trọng");
        patientRepository.save(patient);
    }

    private void saveMedicine(String name, String activeIngredient, String unit, String suggestedDosage, String description) {
        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setActiveIngredient(activeIngredient);
        medicine.setUnit(unit);
        medicine.setSuggestedDosage(suggestedDosage);
        medicine.setDescription(description);
        medicineRepository.save(medicine);
    }
}
