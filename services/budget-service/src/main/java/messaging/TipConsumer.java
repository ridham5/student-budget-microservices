package messaging;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import persistence.Tips_CRUD;

/**
 * Reads tips from the "report-tips" topic and stores them in the Budget
 * service's own tips table. Offsets are committed only after the tip is saved,
 * so a crash mid-batch re-delivers the tip instead of losing it.
 */
public class TipConsumer implements Runnable {
    public static final String TOPIC = "report-tips";

    private final KafkaConsumer<String, String> consumer;

    public TipConsumer() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, env("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"));
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "budget-service");   // replicas share the work
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");  // catch up on tips sent while we were down
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        consumer = new KafkaConsumer<>(props);
    }

    @Override
    public void run() {
        try {
            consumer.subscribe(Collections.singletonList(TOPIC));
            while (true) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofSeconds(1))) {
                    if (record.key() == null || record.value() == null) {
                        continue; // skip malformed messages
                    }
                    Tips_CRUD.insertTip(record.key(), record.value());
                }
                consumer.commitSync();
            }
        } catch (WakeupException e) {
            // shutdown requested
        } finally {
            consumer.close();
        }
    }

    /** Safe to call from another thread: makes poll() throw WakeupException. */
    public void shutdown() {
        consumer.wakeup();
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}
