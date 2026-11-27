package messaging;

import persistence.Tips_CRUD;
import redis.clients.jedis.JedisPubSub;

/** Receives tips from the Report/Tip channel and stores them in the Budget service's tips table. */
public class TipSubscriber extends JedisPubSub {
    @Override
    public void onMessage(String channel, String message) {
        int split = message.indexOf('\n');
        if (split <= 0) {
            System.err.println("Ignoring malformed tip message");
            return;
        }
        String email = message.substring(0, split);
        String tip = message.substring(split + 1);
        Tips_CRUD.insertTip(email, tip);
    }
}
