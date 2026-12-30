package com.agrimeteo.notificationservice;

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
class NotificationServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private com.agrimeteo.notificationservice.messaging.AlertEventsConsumer consumer;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.agrimeteo.notificationservice.messaging.EventPublisher publisher;

    @Test
    void lesPreferencesSontRespecteesEtLesDoublonsIgnores() throws Exception {
        mvc.perform(put("/api/notifications/preferences/amine").with(as("amine", "user"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"weatherAlerts\":true,"
                                + "\"irrigationAlerts\":true,\"pestAlerts\":false,\"sensorAlerts\":true,\"channel\":\"IN_APP\"}"))
                .andExpect(status().isOk());
        var event = com.agrimeteo.notificationservice.messaging.EventEnvelope.of("AlertReadyToSend",
                new com.agrimeteo.notificationservice.messaging.AlertReadyToSend("amine", "p1", "Parcelle", 1L,
                        "Irriguer 5 mm", "Risque HIGH : Mildiou", java.util.List.of(), "HIGH"));
        consumer.onAlertReady(event);
        consumer.onAlertReady(event);

        mvc.perform(get("/api/notifications/user/amine").with(as("amine", "user"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("IRRIGATION_RECOMMENDATION"))
                .andExpect(jsonPath("$[0].status").value("UNREAD"));
        mvc.perform(get("/api/notifications/user/amine").with(as("sami", "user"))).andExpect(status().isForbidden());
    }

    private static JwtRequestPostProcessor as(String username, String role) {
        return jwt().jwt(j -> j.subject(username).claim("preferred_username", username))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
