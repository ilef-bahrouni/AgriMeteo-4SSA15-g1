package com.agrimeteo.pest.messaging;

import java.time.Instant;
import java.util.List;

/** Contient aussi la meteo recue : Irrigation n'a pas besoin de rappeler le service Weather. */
public record PestRiskAssessed(String fieldId, String userId, String fieldName, String cropType,
                               String pestRiskLevel, String pestType, String treatmentInformation,
                               Instant sprayBlockedUntil, double temperature, double humidity, double rainfall,
                               double forecastRainfall, List<String> weatherAlerts) {
}
