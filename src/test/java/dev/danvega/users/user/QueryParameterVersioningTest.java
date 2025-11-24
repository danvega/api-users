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
@ActiveProfiles("query-param")
class QueryParameterVersioningTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnUsersV1UsingQueryParameter() throws Exception {
        mockMvc.perform(get("/api/users/list")
                        .param("version", "1.0"))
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
    void shouldReturnUsersV2UsingQueryParameter() throws Exception {
        mockMvc.perform(get("/api/users/list")
                        .param("version", "v2"))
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
    void shouldReturn400WhenQueryParameterNotProvided() throws Exception {
        mockMvc.perform(get("/api/users/list"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400ForUnsupportedQueryParameterVersion() throws Exception {
        mockMvc.perform(get("/api/users/list")
                        .param("version", "3.0"))
                .andExpect(status().isBadRequest());
    }
}