package esprit.tn.irrigationservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Appel synchrone : dernieres mesures du sol au moment ou l'utilisateur demande une recommandation. */
@FeignClient(name = "sensor-service")
public interface SensorClient {

    @GetMapping("/api/measurements/latest/{fieldId}")
    FieldConditionsDto latest(@PathVariable("fieldId") String fieldId);
}
