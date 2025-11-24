package dev.danvega.users.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("header")
class RequestHeaderVersioningTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnUsersV1UsingRequestHeader() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("X-API-Version", "1.0"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].email").exists())
                .andExpect(jsonPath("$[0].firstName").doesNotExist())
                .andExpect(jsonPath("$[0].lastName").doesNotExist());
    }

    @Test
    void shouldReturnUsersV2UsingRequestHeader() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("X-API-Version", "2.0"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].firstName").exists())
                .andExpect(jsonPath("$[0].lastName").exists())
                .andExpect(jsonPath("$[0].email").exists())
                .andExpect(jsonPath("$[0].name").doesNotExist());
    }

    @Test
    void shouldUseDefaultVersionWhenNoHeaderProvided() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    void shouldReturn400ForUnsupportedHeaderVersion() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("X-API-Version", "3.0"))
                .andExpect(status().isBadRequest());
    }
}