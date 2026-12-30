package esprit.tn.irrigationservice.messaging;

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
    public static final String PEST_RISK = "irrigation.pest-risk-assessed";
    public static final String SENSOR_READING = "irrigation.sensor-reading";
    public static final String NOTIFICATION_SENT = "irrigation.notification-sent";

    @Bean
    public Declarables queues() {
        return new Declarables(
                new DirectExchange(DLX, true, false),
                queue(PEST_RISK), dlq(PEST_RISK), bind(PEST_RISK, "pest.risk.assessed"), bindDlq(PEST_RISK),
                queue(SENSOR_READING), dlq(SENSOR_READING), bind(SENSOR_READING, "sensor.reading.recorded"), bindDlq(SENSOR_READING),
                queue(NOTIFICATION_SENT), dlq(NOTIFICATION_SENT), bind(NOTIFICATION_SENT, "notification.sent"), bindDlq(NOTIFICATION_SENT));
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
