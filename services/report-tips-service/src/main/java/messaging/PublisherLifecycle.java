package messaging;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/** Flushes and closes the Kafka producer when the service shuts down. */
@WebListener
public class PublisherLifecycle implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) { }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        TipPublisher.close();
    }
}
