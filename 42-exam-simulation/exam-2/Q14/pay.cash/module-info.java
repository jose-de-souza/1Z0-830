module pay.cash {
    requires pay.api;
    provides pay.api.Gateway with pay.cash.Cash;
}
