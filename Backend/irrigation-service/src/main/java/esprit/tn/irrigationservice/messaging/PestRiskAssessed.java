package esprit.tn.irrigationservice.messaging;

import java.time.Instant;
import java.util.List;

public record PestRiskAssessed(String fieldId, String userId, String fieldName, String cropType,
                               String pestRiskLevel, String pestType, String treatmentInformation,
                               Instant sprayBlockedUntil, double temperature, double humidity, double rainfall,
                               double forecastRainfall, List<String> weatherAlerts) {
}
