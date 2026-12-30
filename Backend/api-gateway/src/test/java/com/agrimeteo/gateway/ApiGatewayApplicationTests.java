package com.agrimeteo.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(properties = {"eureka.client.enabled=false"})
class ApiGatewayApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void refuseLesRequetesSansToken() {
        WebTestClient.bindToApplicationContext(context).build()
                .get().uri("/api/parcels").exchange().expectStatus().isUnauthorized();
    }
}
