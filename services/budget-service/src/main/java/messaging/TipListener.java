package messaging;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import redis.clients.jedis.Jedis;

/**
 * Starts a background subscriber when the Budget service starts, so tips are
 * received asynchronously while the REST endpoints keep serving requests.
 */
@WebListener
public class TipListener implements ServletContextListener {
    private static final String CHANNEL = "report-tip";
    private volatile boolean running = true;
    private Thread worker;
    private TipSubscriber subscriber;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        final String host = env("REDIS_HOST", "localhost");
        final int port = Integer.parseInt(env("REDIS_PORT", "6379"));
        worker = new Thread(new Runnable() {
            @Override
            public void run() {
                while (running) {
                    try (Jedis jedis = new Jedis(host, port)) {
                        subscriber = new TipSubscriber();
                        jedis.subscribe(subscriber, CHANNEL); // blocks until unsubscribed or disconnected
                    } catch (Exception e) {
                        System.err.println("Tip subscriber disconnected, retrying in 5 s: " + e.getMessage());
                        sleepQuietly(5000);
                    }
                }
            }
        }, "tip-subscriber");
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        running = false;
        if (subscriber != null && subscriber.isSubscribed()) {
            subscriber.unsubscribe();
        }
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}
