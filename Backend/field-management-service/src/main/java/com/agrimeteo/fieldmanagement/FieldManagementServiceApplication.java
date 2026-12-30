package com.agrimeteo.fieldmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class FieldManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FieldManagementServiceApplication.class, args);
    }
}
