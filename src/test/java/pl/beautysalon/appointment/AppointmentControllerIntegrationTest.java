package pl.beautysalon.appointment;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AppointmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private long clientId;
    private long employeeId;
    private long treatmentId;
    private LocalDateTime tomorrowAtTen;

    @BeforeEach
    void createFixtures() throws Exception {
        tomorrowAtTen = LocalDate.now().plusDays(1).atTime(10, 0);

        treatmentId = createAndReturnId("/api/treatments", """
                {"name": "Manicure", "description": "Classic", "durationMinutes": 60, "price": 100.00}
                """);
        employeeId = createAndReturnId("/api/employees", """
                {"firstName": "Ewa", "lastName": "Nowak", "email": "ewa@salon.pl", "treatmentIds": [%d]}
                """.formatted(treatmentId));
        clientId = createAndReturnId("/api/clients", """
                {"firstName": "Anna", "lastName": "Kowalska", "email": "anna@mail.pl", "phone": "+48 123 456 789"}
                """);
    }

    @Test
    @DisplayName("first appointment of a new client gets the 10% first-visit discount")
    void bookAppointment_forNewClient_appliesFirstVisitDiscount() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(tomorrowAtTen)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andExpect(jsonPath("$.finalPrice").value(90.0))
                .andExpect(jsonPath("$.clientName").value("Anna Kowalska"))
                .andExpect(jsonPath("$.employeeName").value("Ewa Nowak"));
    }

    @Test
    @DisplayName("booking an overlapping time slot for the same employee returns 409")
    void bookAppointment_whenSlotOverlaps_returnsConflict() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(tomorrowAtTen)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(tomorrowAtTen.plusMinutes(30))))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("a back-to-back appointment right after the previous one is accepted")
    void bookAppointment_rightAfterPreviousOne_isAccepted() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(tomorrowAtTen)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(tomorrowAtTen.plusMinutes(60))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalPrice").value(100.0));
    }

    @Test
    @DisplayName("booking a date in the past returns 400")
    void bookAppointment_inThePast_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(LocalDateTime.now().minusDays(1))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("a cancelled appointment frees the slot and shows up in the client history")
    void cancelAppointment_freesSlotAndAppearsInHistory() throws Exception {
        MvcResult booked = mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(tomorrowAtTen)))
                .andExpect(status().isCreated())
                .andReturn();
        Number appointmentId = JsonPath.read(booked.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(patch("/api/appointments/{id}/cancel", appointmentId.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(tomorrowAtTen)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/appointments/client/{clientId}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    private String appointmentJson(LocalDateTime start) {
        return """
                {"clientId": %d, "employeeId": %d, "treatmentId": %d, "startTime": "%s"}
                """.formatted(clientId, employeeId, treatmentId, start);
    }

    private long createAndReturnId(String url, String json) throws Exception {
        MvcResult result = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
