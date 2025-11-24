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
@ActiveProfiles("path-segment")
class PathSegmentVersioningTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnUsersUsingPathSegmentVersioning_v1() throws Exception {
        mockMvc.perform(get("/api/1.0/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].email").exists());
    }

    @Test
    void shouldReturnUsersUsingPathSegmentVersioning_v2() throws Exception {
        mockMvc.perform(get("/api/2.0/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].email").exists());
    }

    @Test
    void shouldReturn400ForUnsupportedPathSegmentVersion() throws Exception {
        mockMvc.perform(get("/api/3.0/users"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenPathSegmentNotProvided() throws Exception {
        // When path segment versioning is configured, missing version returns 400
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isBadRequest());
    }
}