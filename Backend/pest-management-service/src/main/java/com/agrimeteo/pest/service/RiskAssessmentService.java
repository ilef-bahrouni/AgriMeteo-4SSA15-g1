package com.agrimeteo.pest.service;

import com.agrimeteo.pest.domain.*;
import com.agrimeteo.pest.messaging.EventPublisher;
import com.agrimeteo.pest.messaging.FieldWeatherUpdated;
import com.agrimeteo.pest.messaging.PestRiskAssessed;
import com.agrimeteo.pest.repository.*;
import com.agrimeteo.pest.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class RiskAssessmentService {

    private final PestTypeRepository pestTypes;
    private final PestObservationRepository observations;
    private final TreatmentRepository treatments;
    private final RiskAssessmentRepository assessments;
    private final EventPublisher publisher;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<RiskAssessment> findAll() {
        return currentUser.isAdmin() ? assessments.findAllByOrderByAssessedAtDesc()
                : assessments.findByUserIdOrderByAssessedAtDesc(currentUser.id());
    }

    /** Retient le ravageur le plus dangereux pour la meteo recue, puis publie PestRiskAssessed. */
    public RiskAssessment assess(FieldWeatherUpdated weather) {
        RiskLevel worst = RiskLevel.LOW;
        PestType pest = null;
        for (PestType candidate : pestTypes.findAll()) {
            RiskLevel level = levelFor(candidate, weather);
            if (pest == null || level.compareTo(worst) > 0) {
                worst = level;
                pest = candidate;
            }
        }
        boolean risky = worst != RiskLevel.LOW;

        RiskAssessment assessment = new RiskAssessment();
        assessment.setFieldId(weather.fieldId());
        assessment.setUserId(weather.userId());
        assessment.setFieldName(weather.fieldName());
        assessment.setCropType(weather.cropType());
        assessment.setRiskLevel(worst);
        assessment.setPestName(risky ? pest.getName() : null);
        assessment.setRecommendation(risky ? pest.getRecommendedTreatment() : "Aucun traitement necessaire.");
        assessment.setTemperature(weather.temperature());
        assessment.setHumidity(weather.humidity());
        assessment.setAssessedAt(Instant.now());
        assessments.save(assessment);

        publisher.publish("pest.risk.assessed", "PestRiskAssessed", new PestRiskAssessed(
                weather.fieldId(), weather.userId(), weather.fieldName(), weather.cropType(), worst.name(),
                assessment.getPestName(), assessment.getRecommendation(), sprayBlockedUntil(weather.fieldId()),
                weather.temperature(), weather.humidity(), weather.rainfall(), weather.forecastRainfall(),
                weather.alerts() == null ? List.of() : weather.alerts()));
        return assessment;
    }

    /** Temperature et humidite favorables = MEDIUM ; avec une observation de moins de 14 jours = HIGH. */
    private RiskLevel levelFor(PestType pest, FieldWeatherUpdated weather) {
        boolean temperature = weather.temperature() >= pest.getMinTemperature()
                && weather.temperature() <= pest.getMaxTemperature();
        boolean humidity = weather.humidity() >= pest.getMinHumidity();
        boolean observed = observations.existsByFieldIdAndPestTypeIdAndObservedAtGreaterThanEqual(
                weather.fieldId(), pest.getId(), LocalDate.now().minusDays(14));
        if (temperature && humidity) {
            return observed ? RiskLevel.HIGH : RiskLevel.MEDIUM;
        }
        return observed ? RiskLevel.MEDIUM : RiskLevel.LOW;
    }

    /** Fin du delai le plus long apres pulverisation, ou null si l'irrigation est libre. */
    private Instant sprayBlockedUntil(String fieldId) {
        LocalDateTime now = LocalDateTime.now();
        return treatments.findByFieldIdAndStatusNot(fieldId, TreatmentStatus.CANCELLED).stream()
                .filter(t -> t.getSprayDate().isBefore(now.plusDays(1)))
                .map(t -> t.getSprayDate().plusHours(t.getWaitingHours()))
                .filter(end -> end.isAfter(now))
                .max(LocalDateTime::compareTo)
                .map(end -> end.atZone(ZoneId.systemDefault()).toInstant())
                .orElse(null);
    }
}
