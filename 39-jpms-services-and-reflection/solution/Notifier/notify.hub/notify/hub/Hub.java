package notify.hub;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import notify.api.Channel;

public final class Hub {
    private Hub() {
    }

    public static List<Channel> channels() {
        List<Channel> channels = new ArrayList<>();
        for (Channel channel : ServiceLoader.load(Channel.class)) {
            channels.add(channel);
        }
        channels.sort(Comparator.comparing(Channel::name));
        return channels;
    }

    public static Optional<Channel> channel(String name) {
        return channels().stream().filter(channel -> channel.name().equals(name)).findFirst();
    }
}
