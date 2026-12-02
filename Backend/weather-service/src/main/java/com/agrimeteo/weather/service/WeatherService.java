package com.agrimeteo.weather.service;

import com.agrimeteo.weather.model.Weather;
import com.agrimeteo.weather.repository.WeatherRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherService {

    private final WeatherRepository weatherRepository;
    private final StringRedisTemplate redisTemplate;

    public WeatherService(WeatherRepository weatherRepository,
                          StringRedisTemplate redisTemplate) {
        this.weatherRepository = weatherRepository;
        this.redisTemplate = redisTemplate;
    }

    public Weather ajouter(Weather weather) {

        if (weather.getId() == null) {
            Long nouvelId = redisTemplate.opsForValue().increment("weather:id");
            weather.setId(nouvelId);
        }

        if (weather.getDateHeure() == null) {
            weather.setDateHeure(LocalDateTime.now());
        }

        return weatherRepository.save(weather);
    }

    public List<Weather> recupererToutes() {
        List<Weather> weatherList = new ArrayList<>();
        weatherRepository.findAll().forEach(weatherList::add);
        return weatherList;
    }

    public Weather recupererParId(Long id) {
        return weatherRepository.findById(id).orElse(null);
    }

    public void supprimer(Long id) {
        weatherRepository.deleteById(id);
    }
}