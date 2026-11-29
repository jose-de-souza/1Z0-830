package shop.mail;

import shop.api.Sender;

public class TestSender implements Sender {
    public TestSender() {
    }

    public String send(String text) {
        return "test " + text;
    }
}
