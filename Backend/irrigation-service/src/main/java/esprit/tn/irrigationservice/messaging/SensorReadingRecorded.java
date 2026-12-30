package esprit.tn.irrigationservice.messaging;

import java.time.Instant;

public record SensorReadingRecorded(Long sensorId, String type, String fieldId, String userId, double value,
                                    String unit, Instant measuredAt) {
}
