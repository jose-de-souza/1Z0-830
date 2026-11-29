package shop.mail;

import shop.api.Sender;

public class MailSender implements Sender {
    public MailSender() {
    }

    public String send(String text) {
        return "mail " + text;
    }
}
