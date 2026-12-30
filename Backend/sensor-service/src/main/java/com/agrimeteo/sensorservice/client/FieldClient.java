package com.agrimeteo.sensorservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Appel synchrone : un capteur ne peut etre pose que sur une parcelle existante. Adresse trouvee par Eureka. */
@FeignClient(name = "field-management-service")
public interface FieldClient {

    @GetMapping("/api/parcels/{id}")
    ParcelDto findById(@PathVariable("id") String id);
}
