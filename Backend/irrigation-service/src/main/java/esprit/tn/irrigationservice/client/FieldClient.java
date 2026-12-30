package esprit.tn.irrigationservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Appel synchrone : verifie que la parcelle existe et qu'elle est accessible a l'utilisateur. */
@FeignClient(name = "field-management-service")
public interface FieldClient {

    @GetMapping("/api/parcels/{id}")
    ParcelDto findById(@PathVariable("id") String id);
}
