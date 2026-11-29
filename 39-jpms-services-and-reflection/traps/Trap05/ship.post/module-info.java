module ship.post {
    requires ship.api;

    provides ship.api.Carrier with ship.post.Post;
    provides ship.api.Carrier with ship.post.Parcel;
}
