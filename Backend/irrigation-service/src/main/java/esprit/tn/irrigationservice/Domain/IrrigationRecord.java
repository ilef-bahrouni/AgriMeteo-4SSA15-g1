package esprit.tn.irrigationservice.Domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "irrigation_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IrrigationRecord {
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @jakarta.validation.constraints.NotNull
    private LocalDateTime irrigationDate;

    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.PositiveOrZero
    private Double waterQuantity;

    private Double duration;

    private String notes;

    @Enumerated(EnumType.STRING)
    private IrrigationStatus status;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne
    @JoinColumn(name = "irrigation_plan_id")
    private IrrigationPlan irrigationPlan;

    @Transient
    @jakarta.validation.constraints.NotNull
    private Long irrigationPlanId;

    @PostLoad
    void fillPlanId() {
        irrigationPlanId = irrigationPlan == null ? null : irrigationPlan.getId();
    }
}
