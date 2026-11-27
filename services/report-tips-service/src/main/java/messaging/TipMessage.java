package messaging;

/** Message format on the Report/Tip channel: "<email>\n<tip>". */
public class TipMessage {
    public static String encode(String email, String tip) {
        return email + "\n" + tip;
    }
}
