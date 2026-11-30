package shop.mail;

import shop.api.Sender;

public class BulkSender implements Sender {
    public BulkSender() {
    }

    public String send(String text) {
        return "bulk " + text;
    }
}
