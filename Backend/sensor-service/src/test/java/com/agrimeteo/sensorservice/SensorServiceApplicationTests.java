package com.agrimeteo.sensorservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "sensor.simulator.enabled=false"
})
class SensorServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
