package com.agrimeteo.sensorservice;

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
class SensorServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.agrimeteo.sensorservice.client.FieldClient fieldClient;

    @Test
    void cycleDeVieDUnCapteur() throws Exception {
        org.mockito.Mockito.when(fieldClient.findById("p1"))
                .thenReturn(new com.agrimeteo.sensorservice.client.ParcelDto("p1", "Parcelle", "amine", "BLE"));
        String body = "{\"code\":\"HUM-1\",\"type\":\"HUMIDITE_SOL\",\"fieldId\":\"p1\"}";
        String location = mvc.perform(post("/api/sensors").with(as("amine", "user"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        String path = location.substring(location.indexOf("/api/"));

        mvc.perform(post(path + "/measurements").with(as("amine", "user"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"value\":27.5}")).andExpect(status().isCreated());
        mvc.perform(get("/api/measurements/latest/p1").with(as("amine", "user")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.soilMoisture").value(27.5));
        mvc.perform(get(path).with(as("sami", "user"))).andExpect(status().isForbidden());
        mvc.perform(delete(path).with(as("amine", "user"))).andExpect(status().isNoContent());
    }

    private static JwtRequestPostProcessor as(String username, String role) {
        return jwt().jwt(j -> j.subject(username).claim("preferred_username", username))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
