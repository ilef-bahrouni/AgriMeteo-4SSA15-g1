package esprit.tn.irrigationservice.Domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "irrigation_recommendations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IrrigationRecommendation {
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;

    private Double recommendedWaterQuantity;

    private LocalDateTime recommendationDate;

    @Enumerated(EnumType.STRING)
    private RecommendationStatus status;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne
    @JoinColumn(name = "irrigation_rule_id")
    private IrrigationRule irrigationRule;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "recommendation",
            cascade = CascadeType.ALL)
    private List<IrrigationPlan> irrigationPlans;

    private String fieldId;

    private String fieldName;

    private String userId;

    /** LOW, MEDIUM ou HIGH. */
    private String priority;

    /** METEO, CAPTEUR ou MANUEL : origine de la recommandation. */
    private String origin;

    /** true quand Notification a confirme l'envoi (evenement NotificationSent). */
    private boolean notified;
}
