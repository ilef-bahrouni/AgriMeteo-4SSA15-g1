package esprit.tn.irrigationservice.Services;

import esprit.tn.irrigationservice.Domain.*;
import esprit.tn.irrigationservice.messaging.AlertReadyToSend;
import esprit.tn.irrigationservice.messaging.EventPublisher;
import esprit.tn.irrigationservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Calcule la quantite d'eau conseillee en mm (1 mm = 1 litre par m2) :
 * besoin de la culture, + 10 % par tranche de 5 degres au-dessus de l'optimum, - pluie,
 * + 20 % si le sol est sous le seuil de la regle active, 0 si le sol est deja humide.
 */
@Service
@RequiredArgsConstructor
public class RecommendationEngine {

    static final double DEFAULT_NEED = 5.0;
    static final double DEFAULT_OPTIMAL_TEMPERATURE = 25.0;
    static final double DEFAULT_SOIL_THRESHOLD = 30.0;
    static final double WET_SOIL = 60.0;

    private final ICropWaterRequirementRepository requirements;
    private final IrrigationRuleRepository rules;
    private final IIrrigationRecommendationRepository recommendations;
    private final EventPublisher publisher;

    @Transactional
    public IrrigationRecommendation recommend(FieldContext context, String origin, List<String> weatherAlerts) {
        IrrigationRule rule = rules.findFirstByActiveTrueOrderByIdDesc().orElse(null);
        double water = waterNeeded(context, rule);
        boolean dry = isDry(context, rule);
        boolean hot = rule != null && rule.getTemperatureThreshold() != null && context.getTemperature() != null
                && context.getTemperature() >= rule.getTemperatureThreshold();
        boolean pest = "HIGH".equals(context.getPestRiskLevel());
        boolean blocked = context.getSprayBlockedUntil() != null && context.getSprayBlockedUntil().isAfter(Instant.now());

        String text = water == 0 ? "Aucune irrigation necessaire aujourd'hui."
                : "Irriguer " + water + " mm (" + water + " L/m2).";
        if (blocked && water > 0) {
            text += " Attendre la fin du delai apres traitement : " + DateTimeFormatter.ofPattern("dd/MM HH:mm")
                    .withZone(ZoneId.systemDefault()).format(context.getSprayBlockedUntil()) + ".";
        }
        if (dry) {
            text += " Sol sec : " + context.getSoilMoisture() + " %.";
        }
        String priority = dry || pest || !weatherAlerts.isEmpty() ? "HIGH" : hot ? "MEDIUM" : "LOW";

        IrrigationRecommendation saved = recommendations.save(IrrigationRecommendation.builder()
                .description(text).recommendedWaterQuantity(water).recommendationDate(LocalDateTime.now())
                .status(RecommendationStatus.PENDING).irrigationRule(rule).fieldId(context.getFieldId())
                .fieldName(context.getFieldName()).userId(context.getUserId()).priority(priority).origin(origin).build());

        String pestAlert = context.getPestType() == null ? null
                : "Risque " + context.getPestRiskLevel() + " : " + context.getPestType() + ". " + context.getTreatmentInformation();
        publisher.publish("alert.ready", "AlertReadyToSend", new AlertReadyToSend(context.getUserId(),
                context.getFieldId(), context.getFieldName(), saved.getId(), text, pestAlert, weatherAlerts, priority));
        return saved;
    }

    public boolean isSoilDry(FieldContext context) {
        return isDry(context, rules.findFirstByActiveTrueOrderByIdDesc().orElse(null));
    }

    boolean isDry(FieldContext context, IrrigationRule rule) {
        double threshold = rule == null || rule.getSoilMoistureThreshold() == null ? DEFAULT_SOIL_THRESHOLD
                : rule.getSoilMoistureThreshold();
        return context.getSoilMoisture() != null && context.getSoilMoisture() < threshold;
    }

    double waterNeeded(FieldContext context, IrrigationRule rule) {
        if (context.getSoilMoisture() != null && context.getSoilMoisture() >= WET_SOIL) {
            return 0;
        }
        CropWaterRequirement crop = context.getCropType() == null ? null
                : requirements.findFirstByCropTypeIgnoreCase(context.getCropType()).orElse(null);
        double need = crop == null ? DEFAULT_NEED : crop.getWaterRequirementPerDay().doubleValue();
        double optimum = crop == null || crop.getOptimalTemperature() == null ? DEFAULT_OPTIMAL_TEMPERATURE
                : crop.getOptimalTemperature();
        if (context.getTemperature() != null && context.getTemperature() > optimum) {
            need *= 1 + (context.getTemperature() - optimum) / 50;
        }
        if (isDry(context, rule)) {
            need *= 1.2;
        }
        need -= context.getRainfall() == null ? 0 : context.getRainfall();
        return Math.max(0, Math.round(need * 10) / 10.0);
    }
}
