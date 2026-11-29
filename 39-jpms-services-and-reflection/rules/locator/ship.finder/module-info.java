module ship.finder {
    requires transitive ship.api;

    exports ship.finder;

    uses ship.api.Carrier;
}
