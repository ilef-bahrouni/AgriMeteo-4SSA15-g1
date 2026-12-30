package com.agrimeteo.weather.controller;

import com.agrimeteo.weather.model.Weather;
import com.agrimeteo.weather.model.TrackedField;
import com.agrimeteo.weather.model.WeatherForecast;
import com.agrimeteo.weather.service.FieldWeatherService;
import com.agrimeteo.weather.service.WeatherService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;
    private final FieldWeatherService fieldWeatherService;

    public WeatherController(WeatherService weatherService, FieldWeatherService fieldWeatherService) {
        this.fieldWeatherService = fieldWeatherService;
        this.weatherService = weatherService;
    }

    @ApiResponse(responseCode = "201", description = "Relevé créé")
    @PostMapping
    public ResponseEntity<Weather> ajouter(@Valid @RequestBody Weather weather) {
        Weather cree = weatherService.ajouter(weather);
        return ResponseEntity.created(URI.create("/api/weather/" + cree.getId())).body(cree);
    }

    @GetMapping
    public ResponseEntity<List<Weather>> recupererToutes() {
        return ResponseEntity.ok(weatherService.recupererToutes());
    }

    @ApiResponse(responseCode = "200", description = "Dernier relevé de la localisation")
    @ApiResponse(responseCode = "404", description = "Aucun relevé pour cette localisation")
    @GetMapping("/current")
    public ResponseEntity<Weather> recupererActuelle(@RequestParam("localisation") String localisation) {
        Weather weather = weatherService.recupererActuelle(localisation);

        if (weather == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(weather);
    }

    @GetMapping("/history")
    public ResponseEntity<List<Weather>> recupererHistorique(@RequestParam("localisation") String localisation) {
        return ResponseEntity.ok(weatherService.recupererHistorique(localisation));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Weather> recupererParId(@PathVariable("id") Long id) {
        Weather weather = weatherService.recupererParId(id);

        if (weather == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(weather);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Weather> modifier(@PathVariable("id") Long id, @Valid @RequestBody Weather weather) {
        Weather modifie = weatherService.modifier(id, weather);
        return modifie == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(modifie);
    }

    // ----- Meteo d'une parcelle -----

    @GetMapping("/fields")
    public List<TrackedField> parcellesSuivies() {
        return fieldWeatherService.parcellesSuivies();
    }

    @GetMapping("/fields/{fieldId}/history")
    public List<Weather> historiqueParcelle(@PathVariable("fieldId") String fieldId) {
        return fieldWeatherService.historique(fieldId);
    }

    @GetMapping("/fields/{fieldId}/forecast")
    public List<WeatherForecast> previsions(@PathVariable("fieldId") String fieldId) {
        return fieldWeatherService.previsions(fieldId);
    }

    @ApiResponse(responseCode = "200", description = "Meteo relue et evenement FieldWeatherUpdated publie")
    @PostMapping("/fields/{fieldId}/refresh")
    public Weather actualiser(@PathVariable("fieldId") String fieldId) {
        return fieldWeatherService.actualiserPourUtilisateur(fieldId);
    }

    @PreAuthorize("hasRole('admin')")
    @ApiResponse(responseCode = "204", description = "Relevé supprimé")
    @ApiResponse(responseCode = "404", description = "Relevé introuvable")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        if (!weatherService.supprimer(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}