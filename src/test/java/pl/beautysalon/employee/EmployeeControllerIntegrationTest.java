package pl.beautysalon.employee;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private long manicureId;
    private long haircutId;

    @BeforeEach
    void createTreatments() throws Exception {
        manicureId = createAndReturnId("/api/treatments", """
                {"name": "Manicure", "description": "Classic", "durationMinutes": 45, "price": 80.00}
                """);
        haircutId = createAndReturnId("/api/treatments", """
                {"name": "Haircut", "durationMinutes": 30, "price": 60.00}
                """);
    }

    @Test
    @DisplayName("POST then GET returns the stored employee with assigned treatments")
    void createEmployee_thenGetById_returnsSavedEmployee() throws Exception {
        long employeeId = createAndReturnId("/api/employees", employeeJson("Ewa", "Nowak", "ewa@salon.pl", manicureId));

        mockMvc.perform(get("/api/employees/{id}", employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ewa"))
                .andExpect(jsonPath("$.email").value("ewa@salon.pl"))
                .andExpect(jsonPath("$.treatmentIds", hasSize(1)))
                .andExpect(jsonPath("$.treatmentIds[0]").value(manicureId));
    }

    @Test
    @DisplayName("GET with treatment filter returns only employees who perform that treatment")
    void findAll_withTreatmentFilter_returnsMatchingEmployees() throws Exception {
        createAndReturnId("/api/employees", employeeJson("Ewa", "Nowak", "ewa@salon.pl", manicureId));
        createAndReturnId("/api/employees", employeeJson("Kasia", "Lis", "kasia@salon.pl", haircutId));

        mockMvc.perform(get("/api/employees").param("treatmentId", String.valueOf(manicureId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Ewa"));
    }

    @Test
    @DisplayName("POST with a duplicated e-mail returns 409")
    void createEmployee_withDuplicatedEmail_returnsConflict() throws Exception {
        createAndReturnId("/api/employees", employeeJson("Ewa", "Nowak", "ewa@salon.pl", manicureId));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Ewa", "Inna", "ewa@salon.pl", haircutId)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST with an unknown treatment returns 404")
    void createEmployee_withUnknownTreatment_returnsNotFound() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Ewa", "Nowak", "ewa@salon.pl", 999999L)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST without treatments returns 400")
    void createEmployee_withoutTreatments_returnsBadRequest() throws Exception {
        String invalidJson = """
                {"firstName": "Ewa", "lastName": "Nowak", "email": "ewa@salon.pl", "treatmentIds": []}
                """;

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    private String employeeJson(String firstName, String lastName, String email, long treatmentId) {
        return """
                {"firstName": "%s", "lastName": "%s", "email": "%s", "treatmentIds": [%d]}
                """.formatted(firstName, lastName, email, treatmentId);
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
