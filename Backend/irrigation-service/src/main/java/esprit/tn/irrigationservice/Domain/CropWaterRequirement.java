package esprit.tn.irrigationservice.Domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "crop_water_requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CropWaterRequirement {
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @jakarta.validation.constraints.NotBlank
    private String cropType;

    private String growthStage;

    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.Positive
    private BigDecimal waterRequirementPerDay;

    private Double optimalTemperature;

    private Double optimalHumidity;

    private String description;
}
