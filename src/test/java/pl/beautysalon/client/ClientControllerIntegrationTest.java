package pl.beautysalon.client;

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
class ClientControllerIntegrationTest {

    private static final String ANNA_JSON = """
            {"firstName": "Anna", "lastName": "Kowalska", "email": "anna@mail.pl", "phone": "+48 600 100 200"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST then GET returns the stored client")
    void registerClient_thenGetById_returnsSavedClient() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ANNA_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("anna@mail.pl"))
                .andReturn();

        Number id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/clients/{id}", id.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Anna"))
                .andExpect(jsonPath("$.lastName").value("Kowalska"))
                .andExpect(jsonPath("$.phone").value("+48 600 100 200"));
    }

    @Test
    @DisplayName("POST with a duplicated e-mail returns 409")
    void registerClient_withDuplicatedEmail_returnsConflict() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ANNA_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ANNA_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST with invalid data returns 400")
    void registerClient_withInvalidData_returnsBadRequest() throws Exception {
        String invalidJson = """
                {"firstName": "", "lastName": "Kowalska", "email": "not-an-email", "phone": "abc"}
                """;

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET with last name filter returns only matching clients")
    void findAll_withLastNameFilter_returnsMatchingClients() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ANNA_JSON))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "Maria", "lastName": "Nowak", "email": "maria@mail.pl"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/clients").param("lastName", "kowal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lastName").value("Kowalska"));
    }

    @Test
    @DisplayName("a deleted client is no longer found")
    void deleteClient_thenGetById_returnsNotFound() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ANNA_JSON))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(delete("/api/clients/{id}", id.longValue()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clients/{id}", id.longValue()))
                .andExpect(status().isNotFound());
    }
}
