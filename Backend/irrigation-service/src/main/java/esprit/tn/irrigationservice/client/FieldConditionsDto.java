package esprit.tn.irrigationservice.client;

public record FieldConditionsDto(String fieldId, Double soilMoisture, Double soilTemperature) {
}
