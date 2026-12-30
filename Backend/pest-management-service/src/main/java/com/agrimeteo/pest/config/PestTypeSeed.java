package com.agrimeteo.pest.config;

import com.agrimeteo.pest.domain.PestType;
import com.agrimeteo.pest.repository.PestTypeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Catalogue de depart (valeurs indicatives, modifiables par l'administrateur). */
@Configuration
public class PestTypeSeed {

    @Bean
    CommandLineRunner seedPestTypes(PestTypeRepository types) {
        return args -> {
            if (types.count() == 0) {
                types.save(type("Mildiou", 10, 26, 75, "Fongicide preventif, eviter l'irrigation par aspersion"));
                types.save(type("Pucerons", 18, 30, 40, "Savon noir ou auxiliaires (coccinelles)"));
                types.save(type("Oidium", 20, 32, 60, "Soufre mouillable en l'absence de forte chaleur"));
            }
        };
    }

    private static PestType type(String name, double min, double max, double humidity, String treatment) {
        PestType type = new PestType();
        type.setName(name);
        type.setMinTemperature(min);
        type.setMaxTemperature(max);
        type.setMinHumidity(humidity);
        type.setRecommendedTreatment(treatment);
        return type;
    }
}
