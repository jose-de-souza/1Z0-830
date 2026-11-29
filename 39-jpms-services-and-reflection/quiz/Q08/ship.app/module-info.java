module ship.app {
    uses ship.app.Rate;
    provides ship.app.Rate with ship.app.Flat;
}
