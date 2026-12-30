package esprit.tn.irrigationservice.Domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "irrigation_systems")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IrrigationSystem {
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @jakarta.validation.constraints.NotBlank
    private String fieldId;

    /** Proprietaire de la parcelle. */
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private String userId;

    @jakarta.validation.constraints.NotBlank
    private String systemName;

    @Enumerated(EnumType.STRING)
    @jakarta.validation.constraints.NotNull
    private IrrigationMethod irrigationMethod;

    private BigDecimal capacity;

    private Double efficiency;

    @Enumerated(EnumType.STRING)
    private SystemStatus status;

    private LocalDate installationDate;
}
