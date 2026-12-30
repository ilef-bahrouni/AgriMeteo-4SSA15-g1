package esprit.tn.irrigationservice.Domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;


    @Entity
    @Table(name = "irrigation_rules")
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class IrrigationRule {
        @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @jakarta.validation.constraints.NotBlank
        private String name;

        private String description;

        private Double temperatureThreshold;

        private Double humidityThreshold;

        @jakarta.validation.constraints.NotNull
        private Double soilMoistureThreshold;

        private Boolean active;

        @com.fasterxml.jackson.annotation.JsonIgnore
        @OneToMany(mappedBy = "irrigationRule",
                cascade = CascadeType.ALL)
        private List<IrrigationRecommendation> recommendations;
    }

