package esprit.tn.irrigationservice.Domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "irrigation_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IrrigationPlan {
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @jakarta.validation.constraints.NotBlank
    private String fieldId;

    /** Proprietaire de la parcelle. */
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private String userId;

    @jakarta.validation.constraints.NotNull
    private LocalDateTime startDate;

    @jakarta.validation.constraints.NotNull
    private LocalDateTime endDate;

    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.PositiveOrZero
    private Double waterQuantity;

    private String description;

    @Enumerated(EnumType.STRING)
    private IrrigationStatus status;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne
    @JoinColumn(name = "recommendation_id")
    private IrrigationRecommendation recommendation;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "irrigationPlan",
            cascade = CascadeType.ALL)
    private List<IrrigationRecord> irrigationRecords;

    /** Lien envoye par le client ; la recommandation elle-meme n'est pas dans le JSON. */
    @Transient
    private Long recommendationId;

    @PostLoad
    void fillRecommendationId() {
        recommendationId = recommendation == null ? null : recommendation.getId();
    }
}
