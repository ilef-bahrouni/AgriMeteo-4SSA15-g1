package com.agrimeteo.weather.service;

import com.agrimeteo.weather.exception.ResourceNotFoundException;
import com.agrimeteo.weather.messaging.EventPublisher;
import com.agrimeteo.weather.messaging.FieldWeatherUpdated;
import com.agrimeteo.weather.model.TrackedField;
import com.agrimeteo.weather.model.Weather;
import com.agrimeteo.weather.model.WeatherForecast;
import com.agrimeteo.weather.provider.WeatherProvider;
import com.agrimeteo.weather.provider.WeatherReport;
import com.agrimeteo.weather.repository.TrackedFieldRepository;
import com.agrimeteo.weather.repository.WeatherForecastRepository;
import com.agrimeteo.weather.repository.WeatherRepository;
import com.agrimeteo.weather.security.CurrentUser;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Meteo des parcelles suivies : lecture du fournisseur, historique, previsions, evenement. */
@Service
@Transactional
public class FieldWeatherService {

    private final TrackedFieldRepository fields;
    private final WeatherRepository weather;
    private final WeatherForecastRepository forecasts;
    private final WeatherProvider provider;
    private final EventPublisher publisher;
    private final CurrentUser currentUser;

    public FieldWeatherService(TrackedFieldRepository fields, WeatherRepository weather,
                               WeatherForecastRepository forecasts, WeatherProvider provider,
                               EventPublisher publisher, CurrentUser currentUser) {
        this.fields = fields;
        this.weather = weather;
        this.forecasts = forecasts;
        this.provider = provider;
        this.publisher = publisher;
        this.currentUser = currentUser;
    }

    public List<TrackedField> parcellesSuivies() {
        return currentUser.isAdmin() ? fields.findAll() : fields.findByUserId(currentUser.id());
    }

    public List<Weather> historique(String fieldId) {
        parcelle(fieldId);
        return weather.findByFieldIdOrderByDateHeureDescIdDesc(fieldId);
    }

    public List<WeatherForecast> previsions(String fieldId) {
        parcelle(fieldId);
        return forecasts.findByFieldIdOrderByDate(fieldId);
    }

    public Weather actualiserPourUtilisateur(String fieldId) {
        return actualiser(parcelle(fieldId));
    }

    @Scheduled(initialDelayString = "${weather.refresh-ms}", fixedDelayString = "${weather.refresh-ms}")
    public void actualiserToutes() {
        fields.findAll().forEach(this::actualiser);
    }

    public Weather actualiser(TrackedField field) {
        WeatherReport report = provider.read(field.getLatitude(), field.getLongitude());
        forecasts.supprimerParcelle(field.getFieldId());
        report.days().forEach(d -> forecasts.save(new WeatherForecast(field.getFieldId(), d.date(), d.min(), d.max(),
                d.rain(), d.wind(), report.source())));

        Weather releve = new Weather(null, field.getLocation(), report.temperature(), report.humidity(),
                report.windSpeed(), "Releve automatique de " + field.getName(), LocalDateTime.now());
        releve.setFieldId(field.getFieldId());
        releve.setUserId(field.getUserId());
        releve.setPluie(report.rainfall());
        releve.setSource(report.source());
        Weather saved = weather.save(releve);

        double rainToCome = report.days().stream().limit(1).mapToDouble(WeatherReport.Day::rain).sum();
        publisher.publish("field.weather.updated", "FieldWeatherUpdated", new FieldWeatherUpdated(
                field.getFieldId(), field.getUserId(), field.getName(), field.getCropType(), report.temperature(),
                report.humidity(), report.rainfall(), report.windSpeed(), rainToCome, alertes(report), report.source()));
        return saved;
    }

    public void arreterSuivi(String fieldId) {
        forecasts.supprimerParcelle(fieldId);
        fields.deleteById(fieldId);
    }

    static List<String> alertes(WeatherReport report) {
        List<String> alerts = new ArrayList<>();
        if (report.days().stream().anyMatch(d -> d.min() <= 0)) {
            alerts.add("Risque de gel");
        }
        if (report.temperature() >= 38 || report.days().stream().anyMatch(d -> d.max() >= 38)) {
            alerts.add("Canicule");
        }
        if (report.days().stream().anyMatch(d -> d.rain() >= 30)) {
            alerts.add("Forte pluie");
        }
        if (report.windSpeed() >= 60 || report.days().stream().anyMatch(d -> d.wind() >= 60)) {
            alerts.add("Vent fort");
        }
        return alerts;
    }

    private TrackedField parcelle(String fieldId) {
        TrackedField field = fields.findById(fieldId)
                .orElseThrow(() -> new ResourceNotFoundException("Parcelle non suivie par le service meteo : " + fieldId));
        currentUser.checkOwner(field.getUserId());
        return field;
    }
}
