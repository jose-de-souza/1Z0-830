package notify.api;

public interface Channel {
    String name();

    String send(String message);
}
