package com.agrimeteo.weather.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lit la meteo reelle sur Open-Meteo (gratuit, sans cle). Si l'API est injoignable, renvoie des donnees
 * de test clairement marquees source=SIMULATION.
 */
@Component
public class WeatherProvider {

    private static final Logger log = LoggerFactory.getLogger(WeatherProvider.class);

    private final RestClient http;
    private final boolean enabled;

    public WeatherProvider(@Value("${weather.provider.url}") String url,
                           @Value("${weather.provider.enabled}") boolean enabled) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.http = RestClient.builder().baseUrl(url).requestFactory(factory).build();
        this.enabled = enabled;
    }

    public WeatherReport read(double latitude, double longitude) {
        if (enabled) {
            try {
                return openMeteo(latitude, longitude);
            } catch (RuntimeException e) {
                log.warn("Open-Meteo injoignable, donnees SIMULEES utilisees : {}", e.getMessage());
            }
        }
        return simulation(latitude, longitude);
    }

    private WeatherReport openMeteo(double latitude, double longitude) {
        JsonNode json = http.get().uri(u -> u.path("/v1/forecast")
                        .queryParam("latitude", latitude).queryParam("longitude", longitude)
                        .queryParam("current", "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m")
                        .queryParam("daily", "temperature_2m_min,temperature_2m_max,precipitation_sum,wind_speed_10m_max")
                        .queryParam("forecast_days", 3).queryParam("timezone", "auto").build())
                .retrieve().body(JsonNode.class);
        if (json == null || !json.has("current") || !json.has("daily")) {
            throw new IllegalStateException("reponse inattendue");
        }
        JsonNode now = json.get("current");
        JsonNode daily = json.get("daily");
        List<WeatherReport.Day> days = new ArrayList<>();
        for (int i = 0; i < daily.get("time").size(); i++) {
            days.add(new WeatherReport.Day(LocalDate.parse(daily.get("time").get(i).asString()),
                    daily.get("temperature_2m_min").get(i).asDouble(), daily.get("temperature_2m_max").get(i).asDouble(),
                    daily.get("precipitation_sum").get(i).asDouble(), daily.get("wind_speed_10m_max").get(i).asDouble()));
        }
        return new WeatherReport("OPEN_METEO", now.get("temperature_2m").asDouble(),
                now.get("relative_humidity_2m").asDouble(), now.get("precipitation").asDouble(),
                now.get("wind_speed_10m").asDouble(), days);
    }

    /** Meme parcelle et meme jour donnent les memes valeurs : la demonstration est reproductible. */
    private WeatherReport simulation(double latitude, double longitude) {
        Random random = new Random(Double.hashCode(latitude) * 31L + Double.hashCode(longitude) + LocalDate.now().toEpochDay());
        double temperature = round(18 + random.nextDouble() * 14);
        List<WeatherReport.Day> days = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            days.add(new WeatherReport.Day(LocalDate.now().plusDays(i), round(temperature - 6), round(temperature + 4),
                    round(random.nextDouble() * 5), round(10 + random.nextDouble() * 25)));
        }
        return new WeatherReport("SIMULATION", temperature, round(55 + random.nextDouble() * 35),
                round(random.nextDouble() * 3), round(5 + random.nextDouble() * 25), days);
    }

    private static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
