package com.agrimeteo.pest.messaging;

import java.util.List;

public record FieldWeatherUpdated(String fieldId, String userId, String fieldName, String cropType,
                                  double temperature, double humidity, double rainfall, double windSpeed,
                                  double forecastRainfall, List<String> alerts, String source) {
}
