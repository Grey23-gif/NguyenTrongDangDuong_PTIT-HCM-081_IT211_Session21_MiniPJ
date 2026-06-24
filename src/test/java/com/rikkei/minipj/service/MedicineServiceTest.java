package com.rikkei.minipj.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.rikkei.minipj.dto.request.MedicineCreateRequest;
import com.rikkei.minipj.dto.response.MedicineResponse;
import com.rikkei.minipj.entity.Medicine;
import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.repository.MedicineRepository;
import com.rikkei.minipj.service.MedicineService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MedicineServiceTest {
    @Mock
    private MedicineRepository medicineRepository;

    @InjectMocks
    private MedicineService medicineService;

    @Test
    void create_shouldSaveMedicine_whenNameIsUnique() {
        MedicineCreateRequest request = new MedicineCreateRequest(
                "Paracetamol 500mg",
                "Paracetamol",
                "viên",
                "1 viên/lần",
                "Giảm đau, hạ sốt",
                true
        );
        when(medicineRepository.existsByNameIgnoreCase("Paracetamol 500mg")).thenReturn(false);
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MedicineResponse response = medicineService.create(request);

        assertThat(response.name()).isEqualTo("Paracetamol 500mg");
        assertThat(response.active()).isTrue();
        verify(medicineRepository).save(any(Medicine.class));
    }

    @Test
    void create_shouldThrowBadRequest_whenNameExists() {
        MedicineCreateRequest request = new MedicineCreateRequest(
                "Paracetamol 500mg",
                null,
                "viên",
                null,
                null,
                null
        );
        when(medicineRepository.existsByNameIgnoreCase("Paracetamol 500mg")).thenReturn(true);

        assertThatThrownBy(() -> medicineService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Tên thuốc đã tồn tại");
    }
}
