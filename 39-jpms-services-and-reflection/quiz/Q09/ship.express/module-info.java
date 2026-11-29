module ship.express {
    requires ship.api;

    provides ship.api.Carrier with ship.express.Express;
}
