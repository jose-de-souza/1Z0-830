package notify.mail;

import notify.api.Channel;

public class Mail implements Channel {
    public Mail() {
    }

    @Override
    public String name() {
        return "mail";
    }

    @Override
    public String send(String message) {
        return "mail: " + message;
    }
}
