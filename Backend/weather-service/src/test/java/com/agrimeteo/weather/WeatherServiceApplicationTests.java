package com.agrimeteo.weather;

import com.agrimeteo.weather.model.Weather;
import com.agrimeteo.weather.repository.WeatherRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@WithMockUser(username = "amine", roles = "user")
class WeatherServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WeatherRepository weatherRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void currentRenvoieLeDernierReleveSansLesDatesFutures() throws Exception {
        enregistrer("Tunis", 20.0, LocalDateTime.now().minusHours(1));
        enregistrer("Tunis", 10.0, LocalDateTime.now().minusDays(1));
        enregistrer("Tunis", 40.0, LocalDateTime.now().plusDays(1));
        enregistrer("Sfax", 30.0, LocalDateTime.now().minusMinutes(1));

        mockMvc.perform(get("/api/weather/current").param("localisation", "tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temperature").value(20.0));
    }

    @Test
    void currentRenvoie404SansReleve() throws Exception {
        mockMvc.perform(get("/api/weather/current").param("localisation", "Inconnue"))
                .andExpect(status().isNotFound());
    }

    @Test
    void historyTrieDuPlusRecentAuPlusAncien() throws Exception {
        enregistrer("Tunis", 10.0, LocalDateTime.now().minusDays(1));
        enregistrer("Tunis", 20.0, LocalDateTime.now().minusHours(1));
        enregistrer("Sfax", 30.0, LocalDateTime.now().minusHours(1));

        mockMvc.perform(get("/api/weather/history").param("localisation", "Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].temperature").value(20.0))
                .andExpect(jsonPath("$[1].temperature").value(10.0));
    }

    @Test
    void localisationEstObligatoire() throws Exception {
        mockMvc.perform(get("/api/weather/current")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/weather/history")).andExpect(status().isBadRequest());
    }

    @Test
    @WithAnonymousUser
    void sansTokenLaReponseEst401() throws Exception {
        mockMvc.perform(get("/api/weather")).andExpect(status().isUnauthorized());
    }

    private void enregistrer(String localisation, Double temperature, LocalDateTime dateHeure) {
        weatherRepository.save(new Weather(null, localisation, temperature, 50.0, 10.0, "Test", dateHeure));
    }
}
