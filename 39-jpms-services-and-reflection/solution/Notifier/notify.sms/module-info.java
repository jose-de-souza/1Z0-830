module notify.sms {
    requires notify.api;

    provides notify.api.Channel with notify.sms.Sms;
}
