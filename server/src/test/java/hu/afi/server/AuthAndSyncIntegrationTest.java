package hu.afi.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class AuthAndSyncIntegrationTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper mapper;
    private String register(String email) throws Exception { String json=mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\""+email+"\",\"password\":\"password123\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(); return mapper.readTree(json).get("accessToken").asText(); }
    @Test void registersAndRejectsDuplicate() throws Exception { register("one@example.com"); mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"one@example.com\",\"password\":\"password123\"}")).andExpect(status().isConflict()); }
    @Test void syncIsUserScopedAndDetectsConflict() throws Exception {
        String token=register("sync@example.com"); String body="{\"games\":[{\"id\":\"11111111-1111-1111-1111-111111111111\",\"baseVersion\":0,\"title\":\"Qwirkle\",\"status\":\"ACTIVE\",\"players\":[],\"turns\":[]}]}";
        mvc.perform(post("/api/v1/sync/push").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.accepted[0].serverVersion").value(1));
        mvc.perform(post("/api/v1/sync/push").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.conflicts[0].id").exists());
        mvc.perform(get("/api/v1/sync/pull?cursor=0").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.games[0].id").value("11111111-1111-1111-1111-111111111111"));
    }
}
