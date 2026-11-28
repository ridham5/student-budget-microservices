package messaging;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Starts the Kafka consumer on a background thread when the Budget service
 * starts, so tips arrive asynchronously while the REST endpoints keep serving.
 */
@WebListener
public class TipListener implements ServletContextListener {
    private TipConsumer consumer;
    private Thread worker;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        consumer = new TipConsumer();
        worker = new Thread(consumer, "tip-consumer");
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (consumer != null) {
            consumer.shutdown();
            try {
                worker.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
