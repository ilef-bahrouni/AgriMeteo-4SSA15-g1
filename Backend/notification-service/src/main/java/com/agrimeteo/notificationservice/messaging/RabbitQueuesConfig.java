package com.agrimeteo.notificationservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Regle du cours : c'est le consommateur qui declare ses queues. Chaque queue a sa dead-letter queue. */
@Configuration
public class RabbitQueuesConfig {

    private static final String DLX = "agrimeteo.dlx";
    public static final String ALERT_READY = "notification.alert-ready";
    public static final String SENSOR_STATUS = "notification.sensor-status";

    @Bean
    public Declarables queues() {
        return new Declarables(
                new DirectExchange(DLX, true, false),
                queue(ALERT_READY), dlq(ALERT_READY), bind(ALERT_READY, "alert.ready"), bindDlq(ALERT_READY),
                queue(SENSOR_STATUS), dlq(SENSOR_STATUS), bind(SENSOR_STATUS, "sensor.status.changed"), bindDlq(SENSOR_STATUS));
    }

    private static Queue queue(String name) {
        return QueueBuilder.durable(name).deadLetterExchange(DLX).deadLetterRoutingKey(name + ".dlq").build();
    }

    private static Queue dlq(String name) {
        return QueueBuilder.durable(name + ".dlq").build();
    }

    private static Binding bind(String queue, String routingKey) {
        return new Binding(queue, Binding.DestinationType.QUEUE, RabbitConverterConfig.EXCHANGE, routingKey, null);
    }

    private static Binding bindDlq(String queue) {
        return new Binding(queue + ".dlq", Binding.DestinationType.QUEUE, DLX, queue + ".dlq", null);
    }
}
