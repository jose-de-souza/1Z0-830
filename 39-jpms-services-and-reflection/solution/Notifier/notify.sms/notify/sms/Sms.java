package notify.sms;

import notify.api.Channel;

public final class Sms implements Channel {
    private final int limit;

    private Sms(int limit) {
        this.limit = limit;
    }

    public static Channel provider() {
        return new Sms(9);
    }

    @Override
    public String name() {
        return "sms";
    }

    @Override
    public String send(String message) {
        String text = message.length() <= limit ? message : message.substring(0, limit) + "...";
        return "sms: " + text;
    }
}
