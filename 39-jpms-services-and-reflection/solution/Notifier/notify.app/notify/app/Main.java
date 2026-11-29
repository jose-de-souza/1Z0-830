package notify.app;

import notify.api.Channel;
import notify.hub.Hub;

public class Main {
    public static void main(String[] args) {
        System.out.println(Hub.channels().stream().map(Channel::name).toList());

        String message = "Order KB-21 has shipped";
        for (String name : new String[] {"mail", "sms", "pager"}) {
            System.out.println(Hub.channel(name)
                    .map(channel -> channel.send(message))
                    .orElse(name + ": no such channel"));
        }

        Module app = Main.class.getModule();
        Module hub = Hub.class.getModule();
        System.out.println(app.canUse(Channel.class) + " " + hub.canUse(Channel.class) + " "
                + hub.getDescriptor().uses().size());
    }
}
