module shop.app {
    requires java.base;
    requires transitive java.logging;
    exports shop.app;
    exports shop.app.internal;
    opens shop.app;
    uses java.lang.Runnable;
    provides java.lang.Runnable with shop.app.Task;
    provides java.lang.Comparable with shop.app.Task;
}
