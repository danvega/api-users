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
@ActiveProfiles("media-type")
class MediaTypeVersioningTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnUsersV1UsingMediaTypeVersioning() throws Exception {
        mockMvc.perform(get("/api/users/media")
                        .accept("application/json;version=1.0"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].email").exists())
                .andExpect(jsonPath("$[0].firstName").doesNotExist())
                .andExpect(jsonPath("$[0].lastName").doesNotExist());
    }

    @Test
    void shouldReturnUsersV2UsingMediaTypeVersioning() throws Exception {
        mockMvc.perform(get("/api/users/media")
                        .accept("application/json;version=2.0"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].firstName").exists())
                .andExpect(jsonPath("$[0].lastName").exists())
                .andExpect(jsonPath("$[0].email").exists())
                .andExpect(jsonPath("$[0].name").doesNotExist());
    }

    @Test
    void shouldUseDefaultVersionWhenNoMediaTypeVersionProvided() throws Exception {
        mockMvc.perform(get("/api/users/media")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    void shouldReturn400ForUnsupportedMediaTypeVersion() throws Exception {
        mockMvc.perform(get("/api/users/media")
                        .accept("application/json;version=3.0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUseDefaultVersionWhenAcceptHeaderNotProvided() throws Exception {
        // When only media type versioning is configured and no Accept header provided,
        // it should use the default version
        mockMvc.perform(get("/api/users/media"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }
}