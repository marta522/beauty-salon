package pl.beautysalon.treatment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.common.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class DefaultTreatmentServiceTest {

    @Mock
    private TreatmentRepository treatmentRepository;

    @InjectMocks
    private DefaultTreatmentService treatmentService;

    private TreatmentRequest manicureRequest() {
        return new TreatmentRequest("Manicure", "Classic manicure", 45, new BigDecimal("80.00"));
    }

    @Test
    @DisplayName("create saves the treatment and returns its data")
    void create_whenNameIsFree_savesAndReturnsResponse() {
        when(treatmentRepository.existsByNameIgnoreCase("Manicure")).thenReturn(false);
        when(treatmentRepository.save(any(Treatment.class))).thenAnswer(invocation -> {
            Treatment saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        TreatmentResponse response = treatmentService.create(manicureRequest());

        assertEquals(1L, response.id());
        assertEquals("Manicure", response.name());
        assertEquals(45, response.durationMinutes());
        assertEquals(new BigDecimal("80.00"), response.price());
    }

    @Test
    @DisplayName("create rejects a duplicated treatment name")
    void create_whenNameAlreadyExists_throwsBusinessRuleException() {
        when(treatmentRepository.existsByNameIgnoreCase("Manicure")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> treatmentService.create(manicureRequest()));

        verify(treatmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("getById throws when the treatment does not exist")
    void getById_whenMissing_throwsResourceNotFoundException() {
        when(treatmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> treatmentService.getById(99L));
    }

    @Test
    @DisplayName("update rejects a name that belongs to another treatment")
    void update_whenNameUsedByAnotherTreatment_throwsBusinessRuleException() {
        Treatment existing = new Treatment("Pedicure", null, 60, new BigDecimal("120.00"));
        existing.setId(2L);
        when(treatmentRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(treatmentRepository.existsByNameIgnoreCaseAndIdNot("Manicure", 2L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> treatmentService.update(2L, manicureRequest()));

        verify(treatmentRepository, never()).save(any());
    }
}
