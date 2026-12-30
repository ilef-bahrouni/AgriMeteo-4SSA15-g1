package com.agrimeteo.notificationservice.web;

import com.agrimeteo.notificationservice.domain.Notification;
import com.agrimeteo.notificationservice.domain.NotificationPreference;
import com.agrimeteo.notificationservice.dto.NotificationRequest;
import com.agrimeteo.notificationservice.dto.PreferenceRequest;
import com.agrimeteo.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/** Contrat defini dans Documentation/Diagrams/api-contracts.md. */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications")
public class NotificationController {

    private final NotificationService service;

    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Notification> create(@Valid @RequestBody NotificationRequest request) {
        Notification created = service.create(request);
        return ResponseEntity.created(URI.create("/api/notifications/" + created.getId())).body(created);
    }

    @GetMapping
    public List<Notification> findAll() {
        return service.findAll();
    }

    @GetMapping("/user/{userId}")
    public List<Notification> findByUser(@PathVariable("userId") String userId) {
        return service.findByUser(userId);
    }

    @GetMapping("/{id}")
    public Notification findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Notification update(@PathVariable("id") Long id, @Valid @RequestBody NotificationRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/read")
    public Notification markAsRead(@PathVariable("id") Long id) {
        return service.markAsRead(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preferences/{userId}")
    public NotificationPreference preferences(@PathVariable("userId") String userId) {
        return service.preferences(userId);
    }

    @PutMapping("/preferences/{userId}")
    public NotificationPreference updatePreferences(@PathVariable("userId") String userId,
                                                    @Valid @RequestBody PreferenceRequest request) {
        return service.updatePreferences(userId, request);
    }
}
