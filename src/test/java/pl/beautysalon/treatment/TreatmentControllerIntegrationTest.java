package pl.beautysalon.treatment;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class TreatmentControllerIntegrationTest {

    private static final String MANICURE_JSON = """
            {"name": "Manicure", "description": "Classic manicure", "durationMinutes": 45, "price": 80.00}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST then GET returns the stored treatment")
    void createTreatment_thenGetById_returnsSavedTreatment() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MANICURE_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Manicure"))
                .andReturn();

        Number id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/treatments/{id}", id.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Manicure"))
                .andExpect(jsonPath("$.durationMinutes").value(45))
                .andExpect(jsonPath("$.price").value(80.0));
    }

    @Test
    @DisplayName("POST with invalid data returns 400")
    void createTreatment_withInvalidData_returnsBadRequest() throws Exception {
        String invalidJson = """
                {"name": "", "durationMinutes": 1, "price": -5}
                """;

        mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST with a duplicated name returns 409")
    void createTreatment_withDuplicatedName_returnsConflict() throws Exception {
        mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MANICURE_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MANICURE_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET with name filter returns only matching treatments")
    void findAll_withNameFilter_returnsMatchingTreatments() throws Exception {
        mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MANICURE_JSON))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Haircut", "durationMinutes": 30, "price": 60.00}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/treatments").param("name", "mani"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Manicure"));
    }

    @Test
    @DisplayName("DELETE of a missing treatment returns 404")
    void deleteTreatment_whenMissing_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/treatments/{id}", 9999))
                .andExpect(status().isNotFound());
    }
}
