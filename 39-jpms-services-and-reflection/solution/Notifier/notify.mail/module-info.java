module notify.mail {
    requires notify.api;

    provides notify.api.Channel with notify.mail.Mail;
}
