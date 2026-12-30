package esprit.tn.irrigationservice.Domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Derniere situation connue d'une parcelle, construite uniquement a partir des evenements recus. */
@Entity
@Table(name = "field_contexts")
@Getter
@Setter
@NoArgsConstructor
public class FieldContext {

    @Id
    private String fieldId;
    private String userId;
    private String fieldName;
    private String cropType;
    private Double temperature;
    private Double humidity;
    private Double rainfall;
    private String pestRiskLevel;
    private String pestType;
    private String treatmentInformation;
    private Instant sprayBlockedUntil;
    private Double soilMoisture;
    private Instant lastDryAlertAt;
}
