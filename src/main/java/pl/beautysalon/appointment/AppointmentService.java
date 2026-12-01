package pl.beautysalon.appointment;

import java.util.List;

public interface AppointmentService {

    AppointmentResponse book(AppointmentRequest request);

    AppointmentResponse getById(Long id);

    List<AppointmentResponse> findByClient(Long clientId);

    AppointmentResponse cancel(Long id);

    AppointmentResponse complete(Long id);
}
