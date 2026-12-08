package pl.beautysalon.treatment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.common.ResourceNotFoundException;

/**
 * Zarządza katalogiem zabiegów, ich cenami i czasem trwania.
 * Nazwa zabiegu jest unikalna bez uwzględniania wielkości liter.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DefaultTreatmentService implements TreatmentService, TreatmentLookup {

    private static final String RESOURCE_NAME = "Treatment";

    private final TreatmentRepository treatmentRepository;

    @Override
    public TreatmentResponse create(TreatmentRequest request) {
        if (treatmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessRuleException("Treatment named '" + request.name() + "' already exists");
        }
        Treatment treatment = new Treatment();
        applyRequest(treatment, request);
        return TreatmentResponse.from(treatmentRepository.save(treatment));
    }

    @Override
    @Transactional(readOnly = true)
    public TreatmentResponse getById(Long id) {
        return TreatmentResponse.from(getEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TreatmentResponse> findAll(String nameFragment) {
        // Pusty fragment oznacza listę wszystkich zabiegów; w przeciwnym razie stosowane jest wyszukiwanie częściowe.
        List<Treatment> treatments = (nameFragment == null || nameFragment.isBlank())
                ? treatmentRepository.findAll()
                : treatmentRepository.findByNameContainingIgnoreCase(nameFragment.trim());
        return treatments.stream().map(TreatmentResponse::from).toList();
    }

    @Override
    public TreatmentResponse update(Long id, TreatmentRequest request) {
        Treatment treatment = getEntity(id);
        if (treatmentRepository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new BusinessRuleException("Treatment named '" + request.name() + "' already exists");
        }
        applyRequest(treatment, request);
        return TreatmentResponse.from(treatmentRepository.save(treatment));
    }

    @Override
    public void delete(Long id) {
        treatmentRepository.delete(getEntity(id));
        treatmentRepository.flush();
    }

    @Override
    @Transactional(readOnly = true)
    public Treatment getEntity(Long id) {
        return treatmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, id));
    }

    private void applyRequest(Treatment treatment, TreatmentRequest request) {
        treatment.setName(request.name().trim());
        treatment.setDescription(request.description());
        treatment.setDurationMinutes(request.durationMinutes());
        treatment.setPrice(request.price());
    }
}
