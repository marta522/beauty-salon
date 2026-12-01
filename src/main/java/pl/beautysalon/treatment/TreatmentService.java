package pl.beautysalon.treatment;

import java.util.List;

public interface TreatmentService {

    TreatmentResponse create(TreatmentRequest request);

    TreatmentResponse getById(Long id);

    /**
     * @param nameFragment optional fragment of the treatment name; blank or null returns all treatments
     */
    List<TreatmentResponse> findAll(String nameFragment);

    TreatmentResponse update(Long id, TreatmentRequest request);

    void delete(Long id);

    /**
     * Returns the entity for use by other modules (employees, appointments).
     */
    Treatment getEntity(Long id);
}
