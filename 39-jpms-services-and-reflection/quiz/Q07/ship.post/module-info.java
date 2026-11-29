module ship.post {
    requires ship.api;

    uses ship.api.Carrier;
    uses ship.api.Carrier;
    provides ship.api.Carrier with ship.post.Post;
    provides ship.api.Tracker with ship.post.Post;
    exports ship.post to ship.app;
}
