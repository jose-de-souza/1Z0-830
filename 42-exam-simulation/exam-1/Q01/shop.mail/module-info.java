module shop.mail {
    requires shop.api;
    requires transitive java.logging;
    provides shop.api.Sender with shop.mail.MailSender, shop.mail.BulkSender;
    provides shop.api.Sender with shop.mail.TestSender;
    exports shop.mail.internal;
    uses shop.api.Sender;
}
