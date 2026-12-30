package com.agrimeteo.weather.service;

import com.agrimeteo.weather.model.Weather;
import com.agrimeteo.weather.repository.WeatherRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherService {

    private final WeatherRepository weatherRepository;

    public WeatherService(WeatherRepository weatherRepository) {
        this.weatherRepository = weatherRepository;
    }

    public Weather ajouter(Weather weather) {

        // L'id est toujours généré par la base : un id envoyé par le client
        // est ignoré pour éviter d'écraser un relevé existant.
        weather.setId(null);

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

    /** Dernier relevé connu de la localisation (les dates futures sont ignorées), ou null. */
    public Weather recupererActuelle(String localisation) {
        return weatherRepository
                .findFirstByLocalisationIgnoreCaseAndDateHeureLessThanEqualOrderByDateHeureDescIdDesc(
                        localisation, LocalDateTime.now())
                .orElse(null);
    }

    /** Relevés passés de la localisation, du plus récent au plus ancien. */
    public List<Weather> recupererHistorique(String localisation) {
        return weatherRepository
                .findByLocalisationIgnoreCaseAndDateHeureLessThanEqualOrderByDateHeureDescIdDesc(
                        localisation, LocalDateTime.now());
    }

    /** Modifie un releve saisi a la main ; null si l'id n'existe pas. */
    public Weather modifier(Long id, Weather donnees) {
        Weather weather = weatherRepository.findById(id).orElse(null);
        if (weather == null) {
            return null;
        }
        weather.setLocalisation(donnees.getLocalisation());
        weather.setTemperature(donnees.getTemperature());
        weather.setHumidite(donnees.getHumidite());
        weather.setVitesseVent(donnees.getVitesseVent());
        weather.setPluie(donnees.getPluie());
        weather.setDescription(donnees.getDescription());
        if (donnees.getDateHeure() != null) {
            weather.setDateHeure(donnees.getDateHeure());
        }
        return weatherRepository.save(weather);
    }

    /** @return false si aucun relevé ne porte cet id */
    public boolean supprimer(Long id) {
        if (!weatherRepository.existsById(id)) {
            return false;
        }
        weatherRepository.deleteById(id);
        return true;
    }
}