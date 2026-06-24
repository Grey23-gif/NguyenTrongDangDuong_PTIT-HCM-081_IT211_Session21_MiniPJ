package com.rikkei.minipj.service;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;

import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.exception.ResourceNotFoundException;
import com.rikkei.minipj.dto.request.MedicineCreateRequest;
import com.rikkei.minipj.dto.response.MedicineResponse;
import com.rikkei.minipj.dto.request.MedicineUpdateRequest;
import com.rikkei.minipj.mapper.MedicineMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class MedicineService {
    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> findAll(String keyword) {
        List<Medicine> medicines = StringUtils.hasText(keyword)
                ? medicineRepository.findByNameContainingIgnoreCase(keyword.trim())
                : medicineRepository.findAll();
        return medicines.stream()
                .map(MedicineMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MedicineResponse findById(Long id) {
        return MedicineMapper.toResponse(getMedicine(id));
    }

    public MedicineResponse create(MedicineCreateRequest request) {
        String name = request.name().trim();
        if (medicineRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Tên thuốc đã tồn tại");
        }
        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setActiveIngredient(clean(request.activeIngredient()));
        medicine.setUnit(request.unit().trim());
        medicine.setSuggestedDosage(clean(request.suggestedDosage()));
        medicine.setDescription(clean(request.description()));
        if (request.active() != null) {
            medicine.setActive(request.active());
        }
        Medicine saved = medicineRepository.save(medicine);
        log.info("ADMIN đã thêm thuốc {}", saved.getName());
        return MedicineMapper.toResponse(saved);
    }

    public MedicineResponse update(Long id, MedicineUpdateRequest request) {
        Medicine medicine = getMedicine(id);
        if (StringUtils.hasText(request.name()) && !medicine.getName().equalsIgnoreCase(request.name().trim())) {
            String newName = request.name().trim();
            if (medicineRepository.existsByNameIgnoreCase(newName)) {
                throw new BadRequestException("Tên thuốc đã tồn tại");
            }
            medicine.setName(newName);
        }
        if (request.activeIngredient() != null) {
            medicine.setActiveIngredient(clean(request.activeIngredient()));
        }
        if (StringUtils.hasText(request.unit())) {
            medicine.setUnit(request.unit().trim());
        }
        if (request.suggestedDosage() != null) {
            medicine.setSuggestedDosage(clean(request.suggestedDosage()));
        }
        if (request.description() != null) {
            medicine.setDescription(clean(request.description()));
        }
        if (request.active() != null) {
            medicine.setActive(request.active());
        }
        log.info("ADMIN đã cập nhật thuốc {}", medicine.getName());
        return MedicineMapper.toResponse(medicine);
    }

    public void disable(Long id) {
        Medicine medicine = getMedicine(id);
        medicine.setActive(false);
        log.info("ADMIN đã vô hiệu hóa thuốc {}", medicine.getName());
    }

    public Medicine getMedicine(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thuốc"));
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
