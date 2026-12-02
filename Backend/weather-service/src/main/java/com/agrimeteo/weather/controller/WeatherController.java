package com.agrimeteo.weather.controller;

import com.agrimeteo.weather.model.Weather;
import com.agrimeteo.weather.service.WeatherService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @PostMapping
    public ResponseEntity<Weather> ajouter(@Valid @RequestBody Weather weather) {
        return ResponseEntity.ok(weatherService.ajouter(weather));
    }

    @GetMapping
    public ResponseEntity<List<Weather>> recupererToutes() {
        return ResponseEntity.ok(weatherService.recupererToutes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Weather> recupererParId(@PathVariable Long id) {
        Weather weather = weatherService.recupererParId(id);

        if (weather == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(weather);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        weatherService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}