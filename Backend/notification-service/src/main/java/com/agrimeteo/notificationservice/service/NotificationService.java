package com.agrimeteo.notificationservice.service;

import com.agrimeteo.notificationservice.domain.*;
import com.agrimeteo.notificationservice.dto.NotificationRequest;
import com.agrimeteo.notificationservice.dto.PreferenceRequest;
import com.agrimeteo.notificationservice.exception.ResourceNotFoundException;
import com.agrimeteo.notificationservice.repository.NotificationPreferenceRepository;
import com.agrimeteo.notificationservice.repository.NotificationRepository;
import com.agrimeteo.notificationservice.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notifications;
    private final NotificationPreferenceRepository preferences;
    private final CurrentUser currentUser;

    /** Enregistre la notification sauf si l'utilisateur a desactive cette categorie. */
    public Optional<Notification> deliver(String userId, String fieldId, NotificationType type, String title,
                                          String message, String priority) {
        if (!preferences.findByUserId(userId).orElseGet(() -> new NotificationPreference(userId)).accepts(type)) {
            return Optional.empty();
        }
        Notification n = new Notification();
        n.setUserId(userId);
        n.setFieldId(fieldId);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setPriority(priority);
        return Optional.of(notifications.save(n));
    }

    public Notification create(NotificationRequest request) {
        Notification n = new Notification();
        apply(n, request);
        return notifications.save(n);
    }

    public Notification update(Long id, NotificationRequest request) {
        Notification n = findById(id);
        apply(n, request);
        return n;
    }

    @Transactional(readOnly = true)
    public List<Notification> findAll() {
        return currentUser.isAdmin() ? notifications.findAll()
                : notifications.findByUserIdOrderByCreatedAtDescIdDesc(currentUser.id());
    }

    @Transactional(readOnly = true)
    public List<Notification> findByUser(String userId) {
        currentUser.checkOwner(userId);
        return notifications.findByUserIdOrderByCreatedAtDescIdDesc(userId);
    }

    public Notification findById(Long id) {
        Notification n = notifications.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification " + id + " introuvable."));
        currentUser.checkOwner(n.getUserId());
        return n;
    }

    public Notification markAsRead(Long id) {
        Notification n = findById(id);
        n.setStatus(NotificationStatus.READ);
        return n;
    }

    public void delete(Long id) {
        notifications.delete(findById(id));
    }

    public NotificationPreference preferences(String userId) {
        currentUser.checkOwner(userId);
        return preferences.findByUserId(userId).orElseGet(() -> preferences.save(new NotificationPreference(userId)));
    }

    public NotificationPreference updatePreferences(String userId, PreferenceRequest request) {
        NotificationPreference p = preferences(userId);
        p.setWeatherAlerts(request.weatherAlerts());
        p.setIrrigationAlerts(request.irrigationAlerts());
        p.setPestAlerts(request.pestAlerts());
        p.setSensorAlerts(request.sensorAlerts());
        return p;
    }

    private static void apply(Notification n, NotificationRequest request) {
        n.setUserId(request.userId());
        n.setTitle(request.title());
        n.setMessage(request.message());
        n.setType(request.type());
    }
}
