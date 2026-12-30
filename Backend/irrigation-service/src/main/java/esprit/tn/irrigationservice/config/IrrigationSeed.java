package esprit.tn.irrigationservice.config;

import esprit.tn.irrigationservice.Domain.CropWaterRequirement;
import esprit.tn.irrigationservice.Domain.IrrigationRule;
import esprit.tn.irrigationservice.repository.ICropWaterRequirementRepository;
import esprit.tn.irrigationservice.repository.IrrigationRuleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/** Valeurs de depart indicatives, modifiables par l'administrateur. */
@Configuration
public class IrrigationSeed {

    @Bean
    CommandLineRunner seedIrrigation(ICropWaterRequirementRepository crops, IrrigationRuleRepository rules) {
        return args -> {
            if (crops.count() == 0) {
                crops.save(crop("TOMATE", "6.0", 24));
                crops.save(crop("BLE", "4.0", 20));
                crops.save(crop("OLIVIER", "2.5", 25));
            }
            if (rules.count() == 0) {
                rules.save(IrrigationRule.builder().name("Regle par defaut").description("Seuils generaux")
                        .temperatureThreshold(32.0).humidityThreshold(40.0).soilMoistureThreshold(30.0).active(true).build());
            }
        };
    }

    private static CropWaterRequirement crop(String type, String need, double temperature) {
        return CropWaterRequirement.builder().cropType(type).growthStage("CROISSANCE")
                .waterRequirementPerDay(new BigDecimal(need)).optimalTemperature(temperature).build();
    }
}
