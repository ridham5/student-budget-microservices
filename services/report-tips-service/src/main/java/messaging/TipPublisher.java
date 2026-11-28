package messaging;

import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

/**
 * Publishes every new tip to the "report-tips" Kafka topic so other services
 * (Budget Management) can react to it without calling this service directly.
 * The user's email is the message key, so all tips for one user land on the
 * same partition and stay in order.
 */
public class TipPublisher {
    public static final String TOPIC = "report-tips";

    private static KafkaProducer<String, String> producer;

    private static synchronized KafkaProducer<String, String> producer() {
        if (producer == null) {
            Properties props = new Properties();
            props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, env("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"));
            props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
            props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
            props.put(ProducerConfig.ACKS_CONFIG, "all");                  // wait until the broker has stored it
            props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");   // retries never create duplicates
            props.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "5000");         // never hang a web request on a dead broker
            producer = new KafkaProducer<>(props);
        }
        return producer;
    }

    /** Sends the tip asynchronously; the HTTP request does not wait for Kafka. */
    public static void publish(String email, String tip) {
        try {
            producer().send(new ProducerRecord<>(TOPIC, email, tip), (metadata, error) -> {
                if (error != null) {
                    System.err.println("Could not publish tip: " + error.getMessage());
                }
            });
        } catch (Exception e) {
            // The report is already saved; a failed publish must not fail the request.
            System.err.println("Could not publish tip: " + e.getMessage());
        }
    }

    public static synchronized void close() {
        if (producer != null) {
            producer.close();
            producer = null;
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}
