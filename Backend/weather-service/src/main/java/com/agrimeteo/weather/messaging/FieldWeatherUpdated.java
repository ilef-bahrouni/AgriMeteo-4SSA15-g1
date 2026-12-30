package com.agrimeteo.weather.messaging;

import java.util.List;

/** alerts : gel, canicule, forte pluie ou vent fort detectes maintenant ou dans les previsions. */
public record FieldWeatherUpdated(String fieldId, String userId, String fieldName, String cropType,
                                  double temperature, double humidity, double rainfall, double windSpeed,
                                  double forecastRainfall, List<String> alerts, String source) {
}
