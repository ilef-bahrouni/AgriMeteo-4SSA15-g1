package com.agrimeteo.pest;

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
class PestManagementServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private com.agrimeteo.pest.service.RiskAssessmentService risks;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.agrimeteo.pest.client.FieldClient fieldClient;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.agrimeteo.pest.messaging.EventPublisher publisher;

    @Test
    void uneObservationRecenteFaitPasserLeRisqueAHigh() throws Exception {
        org.mockito.Mockito.when(fieldClient.findById("p1"))
                .thenReturn(new com.agrimeteo.pest.client.ParcelDto("p1", "Parcelle", "amine", "TOMATE"));
        var weather = new com.agrimeteo.pest.messaging.FieldWeatherUpdated("p1", "amine", "Parcelle", "TOMATE",
                16, 85, 0, 5, 0, java.util.List.of(), "TEST");
        org.assertj.core.api.Assertions.assertThat(risks.assess(weather).getRiskLevel().name()).isEqualTo("MEDIUM");

        String types = mvc.perform(get("/api/pests/types").with(as("amine", "user"))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        int id = com.jayway.jsonpath.JsonPath.<java.util.List<Integer>>read(types, "$[?(@.name=='Mildiou')].id").getFirst();
        mvc.perform(post("/api/pests/observations").with(as("amine", "user")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fieldId\":\"p1\",\"pestTypeId\":" + id + ",\"severity\":\"MEDIUM\"}"))
                .andExpect(status().isCreated());
        org.assertj.core.api.Assertions.assertThat(risks.assess(weather).getRiskLevel().name()).isEqualTo("HIGH");
    }

    @Test
    void seulLAdministrateurModifieLeCatalogue() throws Exception {
        mvc.perform(delete("/api/pests/types/1").with(as("amine", "user"))).andExpect(status().isForbidden());
    }

    private static JwtRequestPostProcessor as(String username, String role) {
        return jwt().jwt(j -> j.subject(username).claim("preferred_username", username))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
