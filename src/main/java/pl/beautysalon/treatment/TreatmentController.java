package pl.beautysalon.treatment;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Warstwa HTTP obsługująca katalog zabiegów salonu. */
@RestController
@RequestMapping("/api/treatments")
@RequiredArgsConstructor
public class TreatmentController {

    private final TreatmentService treatmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TreatmentResponse create(@Valid @RequestBody TreatmentRequest request) {
        return treatmentService.create(request);
    }

    @GetMapping("/{id}")
    public TreatmentResponse getById(@PathVariable Long id) {
        return treatmentService.getById(id);
    }

    @GetMapping
    public List<TreatmentResponse> findAll(@RequestParam(required = false) String name) {
        return treatmentService.findAll(name);
    }

    @PutMapping("/{id}")
    public TreatmentResponse update(@PathVariable Long id, @Valid @RequestBody TreatmentRequest request) {
        return treatmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        treatmentService.delete(id);
    }
}
