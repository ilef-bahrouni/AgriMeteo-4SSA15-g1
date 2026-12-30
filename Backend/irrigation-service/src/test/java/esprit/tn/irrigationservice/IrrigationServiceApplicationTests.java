package esprit.tn.irrigationservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class IrrigationServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private esprit.tn.irrigationservice.messaging.IrrigationEventsConsumer consumer;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private esprit.tn.irrigationservice.client.FieldClient fieldClient;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private esprit.tn.irrigationservice.messaging.EventPublisher publisher;

    @Test
    void lEvenementCreeUneSeuleRecommandationMemeLivreDeuxFois() throws Exception {
        var data = new esprit.tn.irrigationservice.messaging.PestRiskAssessed("p1", "amine", "Parcelle", "TOMATE",
                "HIGH", "Mildiou", "Fongicide", null, 24, 80, 1, 0, java.util.List.of());
        var event = esprit.tn.irrigationservice.messaging.EventEnvelope.of("PestRiskAssessed", data);
        consumer.onPestRiskAssessed(event);
        consumer.onPestRiskAssessed(event);

        mvc.perform(get("/api/irrigation/recommendations").with(as("amine", "user"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].recommendedWaterQuantity").value(5.0))
                .andExpect(jsonPath("$[0].priority").value("HIGH"));
        mvc.perform(get("/api/irrigation/recommendations").with(as("sami", "user")))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void crudDUnPlan() throws Exception {
        org.mockito.Mockito.when(fieldClient.findById("p1"))
                .thenReturn(new esprit.tn.irrigationservice.client.ParcelDto("p1", "Parcelle", "amine", "BLE"));
        String body = "{\"fieldId\":\"p1\",\"startDate\":\"2027-01-02T06:00:00\",\"endDate\":\"2027-01-02T08:00:00\",\"waterQuantity\":12}";
        String path = mvc.perform(post("/api/irrigation/plans").with(as("amine", "user"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        mvc.perform(put(path).with(as("amine", "user")).contentType(MediaType.APPLICATION_JSON)
                .content(body.replace("12}", "15}"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.waterQuantity").value(15));
        mvc.perform(get(path).with(as("sami", "user"))).andExpect(status().isForbidden());
        mvc.perform(delete(path).with(as("amine", "user"))).andExpect(status().isNoContent());
        mvc.perform(get(path).with(as("amine", "user"))).andExpect(status().isNotFound());
    }

    private static JwtRequestPostProcessor as(String username, String role) {
        return jwt().jwt(j -> j.subject(username).claim("preferred_username", username))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
