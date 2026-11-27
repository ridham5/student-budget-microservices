package messaging;

import redis.clients.jedis.Jedis;

/**
 * Publishes every new tip to the Report/Tip channel so other services
 * (Budget Management) can react to it without calling this service directly.
 */
public class TipPublisher {
    public static final String CHANNEL = "report-tip";

    private static final String HOST = env("REDIS_HOST", "localhost");
    private static final int PORT = Integer.parseInt(env("REDIS_PORT", "6379"));

    public static boolean publish(String email, String tip) {
        try (Jedis jedis = new Jedis(HOST, PORT)) {
            jedis.publish(CHANNEL, TipMessage.encode(email, tip));
            return true;
        } catch (Exception e) {
            // The report is already saved; a failed publish must not fail the request.
            System.err.println("Could not publish tip: " + e.getMessage());
            return false;
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}
