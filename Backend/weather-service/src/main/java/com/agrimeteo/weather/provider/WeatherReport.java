package com.agrimeteo.weather.provider;

import java.time.LocalDate;
import java.util.List;

public record WeatherReport(String source, double temperature, double humidity, double rainfall, double windSpeed,
                            List<Day> days) {

    public record Day(LocalDate date, double min, double max, double rain, double wind) {
    }
}
