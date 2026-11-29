module notify.hub {
    requires transitive notify.api;

    exports notify.hub;

    uses notify.api.Channel;
}
