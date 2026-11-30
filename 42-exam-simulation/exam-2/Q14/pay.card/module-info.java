module pay.card {
    requires pay.api;
    provides pay.api.Gateway with pay.card.Card;
}
