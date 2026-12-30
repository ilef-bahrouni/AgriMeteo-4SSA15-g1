package com.agrimeteo.userservice;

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
class UserServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void profilCreeALaPremiereConnexion() throws Exception {
        mvc.perform(get("/api/users/me").with(as("amine", "user")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("amine"));
    }

    @Test
    void la401EtLa403SontDistinguees() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").with(as("amine", "user"))).andExpect(status().isForbidden());
    }

    @Test
    void creationValideeEtUnique() throws Exception {
        String body = "{\"username\":\"sami\",\"email\":\"sami@test.tn\",\"fullName\":\"Sami\"}";
        mvc.perform(post("/api/users").with(as("ahmed", "admin")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/users").with(as("ahmed", "admin")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/users").with(as("ahmed", "admin")).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    private static JwtRequestPostProcessor as(String username, String role) {
        return jwt().jwt(j -> j.subject(username).claim("preferred_username", username))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
