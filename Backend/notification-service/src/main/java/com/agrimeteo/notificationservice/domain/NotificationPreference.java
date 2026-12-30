package com.agrimeteo.notificationservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification_preferences")
@Getter
@Setter
@NoArgsConstructor
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true, length = 100)
    private String userId;

    private boolean weatherAlerts = true;
    private boolean irrigationAlerts = true;
    private boolean pestAlerts = true;
    private boolean sensorAlerts = true;

    /** Seul canal implemente : l'application. */
    @Column(nullable = false, length = 20)
    private String channel = "IN_APP";

    public NotificationPreference(String userId) {
        this.userId = userId;
    }

    public boolean accepts(NotificationType type) {
        return switch (type) {
            case WEATHER_ALERT -> weatherAlerts;
            case IRRIGATION_RECOMMENDATION -> irrigationAlerts;
            case PEST_ALERT -> pestAlerts;
            case SENSOR_ALERT -> sensorAlerts;
        };
    }
}
